import { Component, OnInit, signal, inject, computed, ChangeDetectorRef } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { ProductService } from '../../../core/services/product.service';
import { CartService } from '../../../core/services/cart.service';
import { ReviewService } from '../../../core/services/review.service';
import { OrderService } from '../../../core/services/order.service';
import { AuthService } from '../../../core/services/auth';
import { ProductDTO } from '../../../shared/models/product.model';
import { ReviewDTO } from '../../../shared/models/review.model';
import { SafeDatePipe } from '../../../core/pipes/safe-date.pipe';

@Component({
  selector: 'app-product-detail',
  standalone: true,
  imports: [RouterLink, FormsModule, CommonModule, SafeDatePipe],
  templateUrl: './product-detail.html',
  styleUrl: './product-detail.css'
})
export class ProductDetail implements OnInit {
  private route = inject(ActivatedRoute);
  private productService = inject(ProductService);
  private cartService = inject(CartService);
  private reviewService = inject(ReviewService);
  private orderService = inject(OrderService);
  private authService = inject(AuthService);
  private cdr = inject(ChangeDetectorRef);

  product = signal<ProductDTO | null>(null);
  loading = signal(false);
  addingToCart = signal(false);
  cartSuccess = signal(false);
  quantity = 1;

  reviews = signal<ReviewDTO[]>([]);
  reviewsLoading = signal(false);
  hasPurchased = false;
  showReviewForm = false;
  reviewRating = 5;
  reviewText = '';
  reviewSubmitted = false;
  reviewError = signal<string>('');

  stars = [1, 2, 3, 4, 5];

  canAttemptReview = computed(() => this.authService.isIndividual());

  ngOnInit(): void {
    const id = Number(this.route.snapshot.paramMap.get('id'));
    if (id) {
      this.loading.set(true);
      this.productService.getProduct(id).subscribe({
        next: (data) => {
          this.product.set(data);
          this.loading.set(false);
          this.loadReviews(id);
          this.checkPurchaseForProduct(id);
        },
        error: () => this.loading.set(false)
      });
    }
  }

  private loadReviews(productId: number): void {
    this.reviewsLoading.set(true);
    this.reviewService.getProductReviews(productId).subscribe({
      next: (rows) => {
        this.reviews.set(rows);
        this.reviewsLoading.set(false);
      },
      error: () => this.reviewsLoading.set(false)
    });
  }

  private checkPurchaseForProduct(productId: number): void {
    if (!this.authService.isIndividual()) {
      this.hasPurchased = false;
      return;
    }
    this.orderService.getProfileOrders().subscribe({
      next: (orders) => {
        const deliveredOrders = orders.filter(o => o.status === 'DELIVERED');
        this.hasPurchased = deliveredOrders.some((o) =>
          (o.items ?? []).some((i) => i.productId === productId)
        );
        if (this.hasPurchased && !this.reviewSubmitted) {
          this.showReviewForm = true;
        }
        this.cdr.detectChanges();
      },
      error: () => {
        this.hasPurchased = false;
      }
    });
  }

  getCategoryEmoji(categoryName: string | null | undefined): string {
    const map: Record<string, string> = {
      Electronics: '📱',
      Clothing: '👕',
      'Home & Garden': '🏠',
      Sports: '⚽',
      Books: '📚',
      Beauty: '💄',
      Toys: '🧸',
      Food: '🍎',
      Automotive: '🚗',
      Other: '📦'
    };
    return map[categoryName ?? ''] ?? '📦';
  }

  getAverageRating(): number {
    const list = this.reviews();
    if (!list.length) return 0;
    return list.reduce((sum, r) => sum + r.starRating, 0) / list.length;
  }

  getSortedReviews(): ReviewDTO[] {
    return [...this.reviews()].sort((a, b) => b.starRating - a.starRating);
  }

  reviewerInitial(review: any): string {
    if (review.userFirstName) return review.userFirstName[0].toUpperCase();
    return (review.userEmail?.trim()?.[0] ?? '?').toUpperCase();
  }

  reviewerLabel(review: any): string {
    if (review.userFirstName || review.userLastName) {
      return `${review.userFirstName ?? ''} ${review.userLastName ?? ''}`.trim();
    }
    const at = review.userEmail?.indexOf('@') ?? -1;
    return at > 0 ? review.userEmail.slice(0, at) : review.userEmail;
  }

  addToCart(): void {
    if (!this.product()) return;
    this.addingToCart.set(true);
    this.cartService.addItem(this.product()!.id, this.quantity).subscribe({
      next: () => {
        this.addingToCart.set(false);
        this.cartSuccess.set(true);
        setTimeout(() => this.cartSuccess.set(false), 3000);
      },
      error: () => this.addingToCart.set(false)
    });
  }

  submitReview(): void {
    const p = this.product();
    if (!this.reviewText.trim() || !p || !this.hasPurchased) return;
    this.reviewError.set('');
    this.reviewService.createReview(p.id, this.reviewRating, this.reviewText.trim()).subscribe({
      next: () => {
        this.reviewSubmitted = true;
        this.showReviewForm = false;
        this.reviewText = '';
        this.reviewRating = 5;
        this.loadReviews(p.id);
      },
      error: (err) => {
        const msg = err?.error?.message ?? err?.error ?? 'Failed to submit review.';
        this.reviewError.set(typeof msg === 'string' ? msg : 'Failed to submit review.');
      }
    });
  }
}
