import { Injectable } from '@angular/core';
import { ApiService } from './api';
import { Observable } from 'rxjs';
import { CartDTO } from '../../shared/models/cart.model';

@Injectable({ providedIn: 'root' })
export class CartService {
  constructor(private api: ApiService) {}

  // GET /api/cart
  getCart(): Observable<CartDTO> {
    return this.api.get<CartDTO>('/cart');
  }

  // POST /api/cart/items
  addItem(productId: number, quantity: number): Observable<CartDTO> {
    return this.api.post<CartDTO>(`/cart/items?productId=${productId}&quantity=${quantity}`, {});
  }

  // PUT /api/cart/items/{itemId}
  updateItem(itemId: number, quantity: number): Observable<CartDTO> {
    return this.api.put<CartDTO>(`/cart/items/${itemId}?quantity=${quantity}`);
  }

  // DELETE /api/cart/items/{itemId}
  removeItem(itemId: number): Observable<CartDTO> {
    return this.api.delete<CartDTO>(`/cart/items/${itemId}`);
  }

  // DELETE /api/cart
  clearCart(): Observable<void> {
    return this.api.delete<void>('/cart');
  }
}
