import { Component, DestroyRef, OnInit, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ProductService } from '../../../core/services/product.service';
import { ProductDTO } from '../../../shared/models/product.model';

@Component({
  selector: 'app-product-list',
  standalone: true,
  imports: [FormsModule, RouterLink],
  templateUrl: './product-list.html',
  styleUrl: './product-list.css'
})
export class ProductList implements OnInit {
  private productService = inject(ProductService);
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private destroyRef = inject(DestroyRef);

  products = signal<ProductDTO[]>([]);
  loading = signal(false);
  searchTerm = signal('');
  selectedCategory = signal('');

  categories = ['All', 'Electronics', 'Clothing', 'Home & Garden', 'Sports', 'Books', 'Beauty', 'Toys', 'Food', 'Automotive', 'Other'];

  ngOnInit(): void {
    this.route.queryParamMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      this.applyCategoryFromUrl(params.get('category'));
    });
    this.loadProducts();
  }

  /** Ana sayfa veya paylaşılan link: ?category=Electronics */
  private applyCategoryFromUrl(raw: string | null): void {
    if (!raw?.trim()) {
      this.selectedCategory.set('');
      return;
    }
    const name = decodeURIComponent(raw.trim());
    const known = this.categories.filter((c) => c !== 'All');
    const match =
      known.find((c) => c.toLowerCase() === name.toLowerCase()) ??
      known.find((c) => c === name);
    this.selectedCategory.set(match ?? name);
  }

  loadProducts(): void {
    this.loading.set(true);
    this.productService.getAllProducts().subscribe({
      next: (data) => {
        this.products.set(data);
        this.loading.set(false);
      },
      error: (err) => {
        console.error('Products could not be loaded:', err);
        this.loading.set(false);
      }
    });
  }

  get filteredProducts(): ProductDTO[] {
    return this.products().filter((p: ProductDTO) => {
      const matchSearch = !this.searchTerm() ||
        p.name.toLowerCase().includes(this.searchTerm().toLowerCase());
      const matchCategory = !this.selectedCategory() || this.selectedCategory() === 'All' ||
        p.categoryName === this.selectedCategory();
      return matchSearch && matchCategory;
    });
  }

  setSearch(value: string): void {
    this.searchTerm.set(value);
  }

  setCategory(cat: string): void {
    const next = cat === 'All' ? '' : cat;
    this.selectedCategory.set(next);
    this.router.navigate([], {
      relativeTo: this.route,
      queryParams: { category: next || null },
      queryParamsHandling: 'merge',
      replaceUrl: true,
    });
  }

  getCategoryEmoji(categoryName: string | null | undefined): string {
    const map: Record<string, string> = {
      'Electronics': '📱', 'Clothing': '👕', 'Home & Garden': '🏠',
      'Sports': '⚽', 'Books': '📚', 'Beauty': '💄',
      'Toys': '🧸', 'Food': '🍎', 'Automotive': '🚗', 'Other': '📦'
    };
    return categoryName ? (map[categoryName] ?? '📦') : '📦';
  }
}
