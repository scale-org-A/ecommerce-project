import { Injectable } from '@angular/core';
import { ApiService } from './api';
import { Observable } from 'rxjs';
import { OrderDTO, OrderStatus } from '../../shared/models/order.model';

@Injectable({ providedIn: 'root' })
export class OrderService {
  constructor(private api: ApiService) {}

  // GET /api/orders/my — kullanıcının kendi siparişleri
  getMyOrders(): Observable<OrderDTO[]> {
    return this.api.get<OrderDTO[]>('/orders/my');
  }

  /** GET /api/profile/orders — bireysel kullanıcı sipariş geçmişi (ProfileController) */
  getProfileOrders(): Observable<OrderDTO[]> {
    return this.api.get<OrderDTO[]>('/profile/orders');
  }

  // GET /api/orders/store — corporate mağazasının siparişleri
  getStoreOrders(): Observable<OrderDTO[]> {
    return this.api.get<OrderDTO[]>('/orders/store');
  }

  // GET /api/orders/{id}
  getOrder(id: number): Observable<OrderDTO> {
    return this.api.get<OrderDTO>(`/orders/${id}`);
  }

  // PUT /api/orders/{id}/status — durum güncelle
  updateOrderStatus(id: number, status: OrderStatus): Observable<OrderDTO> {
    return this.api.put<OrderDTO>(`/orders/${id}/status?status=${status}`);
  }

  // PUT /api/orders/{id}/cancel
  cancelOrder(id: number): Observable<OrderDTO> {
    return this.api.put<OrderDTO>(`/orders/${id}/cancel`);
  }

  // PUT /api/orders/{id}/shipment — kargo bilgisi girme
updateShipment(id: number, shipmentData: any): Observable<OrderDTO> {
  return this.api.put<OrderDTO>(`/orders/${id}/shipment`, shipmentData);
}
}
