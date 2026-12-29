import { Injectable } from '@angular/core';
import { ApiService } from './api';
import { Observable } from 'rxjs';
import { ReviewDTO } from '../../shared/models/review.model';

@Injectable({ providedIn: 'root' })
export class ReviewService {
  constructor(private api: ApiService) {}

  // GET /api/reviews/product/{productId}
  getProductReviews(productId: number): Observable<ReviewDTO[]> {
    return this.api.get<ReviewDTO[]>(`/reviews/product/${productId}`);
  }

  // GET /api/reviews/all — ADMIN
  getAllReviews(): Observable<ReviewDTO[]> {
    return this.api.get<ReviewDTO[]>('/reviews/all');
  }

  // POST /api/reviews — INDIVIDUAL
  createReview(productId: number, starRating: number, reviewText: string): Observable<ReviewDTO> {
    return this.api.post<ReviewDTO>(`/reviews?productId=${productId}&starRating=${starRating}&reviewText=${encodeURIComponent(reviewText)}`, {});
  }

  // PUT /api/reviews/{id}/approve — ADMIN
  approveReview(id: number): Observable<ReviewDTO> {
    return this.api.put<ReviewDTO>(`/reviews/${id}/approve`);
  }

  // DELETE /api/reviews/{id}
  deleteReview(id: number): Observable<void> {
    return this.api.delete<void>(`/reviews/${id}`);
  }
}