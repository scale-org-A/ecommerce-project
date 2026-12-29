import { Injectable } from '@angular/core';
import { ApiService } from './api';
import { Observable } from 'rxjs';
import { ReturnDTO } from '../../shared/models/return.model';

@Injectable({ providedIn: 'root' })
export class ReturnService {
  constructor(private api: ApiService) {}

  // GET /api/returns/my — INDIVIDUAL
  getMyReturns(): Observable<ReturnDTO[]> {
    return this.api.get<ReturnDTO[]>('/returns/my');
  }

  // GET /api/returns/store — CORPORATE
  getStoreReturns(): Observable<ReturnDTO[]> {
    return this.api.get<ReturnDTO[]>('/returns/store');
  }

  // GET /api/returns/{id}
  getReturn(id: number): Observable<ReturnDTO> {
    return this.api.get<ReturnDTO>(`/returns/${id}`);
  }

  // POST /api/returns
  createReturn(orderId: number, reason: string): Observable<ReturnDTO> {
    return this.api.post<ReturnDTO>(`/returns?orderId=${orderId}&reason=${encodeURIComponent(reason)}`, {});
  }

  // PUT /api/returns/{id}/approve — CORPORATE
  approveReturn(id: number, refundAmount: number): Observable<ReturnDTO> {
    return this.api.put<ReturnDTO>(`/returns/${id}/approve?refundAmount=${refundAmount}`);
  }

  // PUT /api/returns/{id}/reject — CORPORATE
  rejectReturn(id: number, notes: string): Observable<ReturnDTO> {
    return this.api.put<ReturnDTO>(`/returns/${id}/reject?notes=${encodeURIComponent(notes)}`);
  }
}