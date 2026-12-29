import { Injectable } from '@angular/core';
import { ApiService } from './api';
import { Observable } from 'rxjs';
import { UserDTO } from '../../shared/models/user.model';
import { OrderDTO } from '../../shared/models/order.model';
import { ReviewDTO } from '../../shared/models/review.model';

@Injectable({ providedIn: 'root' })
export class ProfileService {
  constructor(private api: ApiService) {}

  // GET /api/profile
  getProfile(): Observable<UserDTO> {
    return this.api.get<UserDTO>('/profile');
  }

  // PUT /api/profile
  updateProfile(updates: Partial<UserDTO>): Observable<UserDTO> {
    return this.api.put<UserDTO>('/profile', updates);
  }

  // PUT /api/profile/password
  changePassword(currentPassword: string, newPassword: string): Observable<any> {
    return this.api.put<any>('/profile/password', { currentPassword, newPassword });
  }

  // DELETE /api/profile
deleteAccount(): Observable<any> {
  return this.api.delete<any>('/profile');
}

  // GET /api/profile/orders
  getOrderHistory(): Observable<OrderDTO[]> {
    return this.api.get<OrderDTO[]>('/profile/orders');
  }

  // GET /api/profile/reviews
  getMyReviews(): Observable<ReviewDTO[]> {
    return this.api.get<ReviewDTO[]>('/profile/reviews');
  }

  // GET /api/profile/store-reviews — CORPORATE
  getStoreReviews(): Observable<ReviewDTO[]> {
    return this.api.get<ReviewDTO[]>('/profile/store-reviews');
  }

  // GET /api/profile/activity — kendi aktiviteleri
getMyActivity(): Observable<any[]> {
  return this.api.get<any[]>('/profile/activity');
}

// GET /api/profile/store/activity — mağaza aktiviteleri (CORPORATE)
getStoreActivity(): Observable<any[]> {
  return this.api.get<any[]>('/profile/store/activity');
}
}
