import { Component, OnInit, signal, inject } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CartService } from '../../core/services/cart.service';
import { CartDTO, CartItemDTO } from '../../shared/models/cart.model';

@Component({
  selector: 'app-cart',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './cart.html',
  styleUrl: './cart.css'
})
export class Cart implements OnInit {
  private cartService = inject(CartService);

  cart = signal<CartDTO | null>(null);
  loading = signal(false);
  error = signal(false);

  get cartItems(): CartItemDTO[] {
    return this.cart()?.items ?? [];
  }

  get total(): string {
    return (this.cart()?.grandTotal ?? 0).toFixed(2);
  }

  ngOnInit(): void {
    this.loadCart();
  }

  loadCart(): void {
    this.loading.set(true);
    this.error.set(false);
    this.cartService.getCart().subscribe({
      next: (data) => {
        this.cart.set(data);
        this.loading.set(false);
      },
      error: () => {
        this.loading.set(false);
        this.error.set(true);
      }
    });
  }

  removeItem(itemId: number): void {
    this.cartService.removeItem(itemId).subscribe({
      next: (data) => this.cart.set(data),
      error: () => {}
    });
  }

  updateQuantity(itemId: number, quantity: number): void {
    if (quantity < 1) {
      this.removeItem(itemId);
      return;
    }
    this.cartService.updateItem(itemId, quantity).subscribe({
      next: (data) => this.cart.set(data),
      error: () => {}
    });
  }
}
