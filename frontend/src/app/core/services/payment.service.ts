import { Injectable } from '@angular/core';
import { ApiService } from './api';
import { Observable } from 'rxjs';

/** Backend `PaymentResponse` */
export interface PaymentResponse {
  clientSecret: string;
  paymentIntentId: string;
  amount: number;
}

@Injectable({ providedIn: 'root' })
export class PaymentService {
  constructor(private api: ApiService) {}

  /** Backend uses the whole cart; no store filter. Query: `paymentIntentId` for confirm. */
  createPaymentIntent(): Observable<PaymentResponse> {
    return this.api.post<PaymentResponse>('/payment/create-intent', {});
  }

  confirmPayment(paymentIntentId: string): Observable<{ message: string }> {
    return this.api.post<{ message: string }>(
      '/payment/confirm',
      {},
      { paymentIntentId }
    );
  }
}
