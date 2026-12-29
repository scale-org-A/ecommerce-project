import { Injectable } from '@angular/core';
import { ApiService } from './api';
import { Observable } from 'rxjs';
import { UserDTO } from '../../shared/models/user.model';
import { StoreDTO } from '../../shared/models/store.model';

@Injectable({ providedIn: 'root' })
export class AdminService {
  constructor(private api: ApiService) {}

  // GET /api/admin/users
  getAllUsers(): Observable<UserDTO[]> {
    return this.api.get<UserDTO[]>('/admin/users');
  }

  // PUT /api/admin/users/{id}/suspend
  suspendUser(id: number): Observable<{ message: string }> {
    return this.api.put<{ message: string }>(`/admin/users/${id}/suspend`);
  }

  // PUT /api/admin/users/{id}/activate
  activateUser(id: number): Observable<{ message: string }> {
    return this.api.put<{ message: string }>(`/admin/users/${id}/activate`);
  }

  // DELETE /api/admin/users/{id}
  deleteUser(id: number): Observable<{ message: string }> {
    return this.api.delete<{ message: string }>(`/admin/users/${id}`);
  }


  // GET /api/admin/analytics
  getPlatformAnalytics(): Observable<Record<string, number>> {
    return this.api.get<Record<string, number>>('/admin/analytics');
  }

  // GET /api/admin/stores
  getAllStores(): Observable<StoreDTO[]> {
    return this.api.get<StoreDTO[]>('/admin/stores');
  }

  // PUT /api/admin/stores/{id}/status
  updateStoreStatus(id: number, status: string): Observable<StoreDTO> {
    return this.api.put<StoreDTO>(`/admin/stores/${id}/status?status=${status}`);
  }

  // GET /api/admin/users/{id}
getUserById(id: number): Observable<UserDTO> {
  return this.api.get<UserDTO>(`/admin/users/${id}`);
}
}
