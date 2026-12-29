import { Injectable } from '@angular/core';
import { ApiService } from './api';
import { Observable } from 'rxjs';

@Injectable({ providedIn: 'root' })
export class AnalyticsService {
  constructor(private api: ApiService) {}

  private dateParams(startDate?: string, endDate?: string): Record<string, string> {
    const p: Record<string, string> = {};
    if (startDate) p['startDate'] = startDate;
    if (endDate) p['endDate'] = endDate;
    return p;
  }

  // INDIVIDUAL
  getMyAnalytics(startDate?: string, endDate?: string): Observable<any> {
    return this.api.get<any>('/analytics/my', this.dateParams(startDate, endDate));
  }
 getMyMonthlySpending(startDate?: string, endDate?: string): Observable<any[]> {
    return this.api.get<any[]>('/analytics/my/monthly', this.dateParams(startDate, endDate));
  }
  getMyCategorySpending(startDate?: string, endDate?: string): Observable<any[]> {
    return this.api.get<any[]>('/analytics/my/categories', this.dateParams(startDate, endDate));
  }
  getRecommendations(): Observable<any[]> {
    return this.api.get<any[]>('/analytics/recommendations');
  }

  // CORPORATE
  getStoreAnalytics(startDate?: string, endDate?: string): Observable<any> {
    return this.api.get<any>('/analytics/store', this.dateParams(startDate, endDate));
  }
  getStoreMonthlyRevenue(startDate?: string, endDate?: string): Observable<any[]> {
    return this.api.get<any[]>('/analytics/store/monthly', this.dateParams(startDate, endDate));
  }
 getTopProducts(startDate?: string, endDate?: string): Observable<any[]> {
  return this.api.get<any[]>('/analytics/store/top-products', this.dateParams(startDate, endDate));
}
getStoreCategoryRevenue(startDate?: string, endDate?: string): Observable<any[]> {
  return this.api.get<any[]>('/analytics/store/categories', this.dateParams(startDate, endDate));
}
  getStoreOrderStatus(): Observable<any[]> {
    return this.api.get<any[]>('/analytics/store/order-status');
  }
  getStoreRatingDistribution(): Observable<any[]> {
    return this.api.get<any[]>('/analytics/store/rating-distribution');
  }

  // ADMIN
  getAdminAnalytics(startDate?: string, endDate?: string): Observable<any> {
    return this.api.get<any>('/analytics/admin', this.dateParams(startDate, endDate));
  }
  getPlatformMonthlyRevenue(startDate?: string, endDate?: string): Observable<any[]> {
    return this.api.get<any[]>('/analytics/admin/monthly', this.dateParams(startDate, endDate));
  }
  getTopStores(startDate?: string, endDate?: string): Observable<any[]> {
    return this.api.get<any[]>('/analytics/admin/top-stores', this.dateParams(startDate, endDate));
  }
  getTopCategories(startDate?: string, endDate?: string): Observable<any[]> {
    return this.api.get<any[]>('/analytics/admin/top-categories', this.dateParams(startDate, endDate));
  }
  getPlatformOrderStatus(startDate?: string, endDate?: string): Observable<any[]> {
    return this.api.get<any[]>('/analytics/admin/order-status', this.dateParams(startDate, endDate));
  }
  getCrossStore(): Observable<any[]> {
    return this.api.get<any[]>('/analytics/admin/cross-store');
  }
  getShipmentPerformance(): Observable<any[]> {
    return this.api.get<any[]>('/analytics/admin/shipment-performance');
  }
}
