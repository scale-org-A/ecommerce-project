import { Injectable, inject } from '@angular/core';
import { Observable, forkJoin, of } from 'rxjs';
import { switchMap, map, catchError } from 'rxjs/operators';
import { ApiService } from './api';

@Injectable({ providedIn: 'root' })
export class ChatService {
  private api = inject(ApiService);

  askWithContext(question: string, role: 'corporate' | 'admin' | 'individual'): Observable<string> {
    const dataRequests = role === 'corporate'
      ? this.getCorporateContext()
      : role === 'admin'
      ? this.getAdminContext()
      : this.getIndividualContext();

    return dataRequests.pipe(
      switchMap(context =>
        this.api.post<{ answer: string }>('/chat/ask', {
          question,
          context: JSON.stringify(context)
        }).pipe(
          map(r => r.answer),
          catchError(() => of('Sorry, I could not connect to the AI service. Please try again.'))
        )
      )
    );
  }

  private getCorporateContext(): Observable<any> {
    return forkJoin({
      analytics: this.api.get<any>('/analytics/store').pipe(catchError(() => of({}))),
      topProducts: this.api.get<any[]>('/analytics/store/top-products').pipe(catchError(() => of([]))),
      categories: this.api.get<any[]>('/analytics/store/categories').pipe(catchError(() => of([]))),
      orderStatus: this.api.get<any[]>('/analytics/store/order-status').pipe(catchError(() => of([]))),
     reviews: this.api.get<any[]>('/profile/store-reviews').pipe(
        map((r: any[]) => (r ?? []).slice(0, 20).map(rv => ({
          customer: `${rv.userFirstName ?? ''} ${rv.userLastName ?? ''}`.trim() || rv.userEmail,
          product: rv.productName,
          rating: rv.starRating,
          comment: rv.reviewText,
          date: rv.createdAt
        }))),
        catchError(() => of([]))
      ),
      customers: this.api.get<any[]>('/profile/store/customers').pipe(
        map((c: any[]) => (c ?? []).slice(0, 20).map(cu => ({
          email: cu.email,
          totalOrders: cu.totalOrders,
          totalSpent: cu.totalSpent
        }))),
        catchError(() => of([]))
      ),
      recentOrders: this.api.get<any[]>('/orders/store').pipe(
        map((orders: any[]) => (orders ?? [])
          .sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)))
          .slice(0, 10)
          .map(o => ({
            id: o.id,
            customer: o.userEmail,
            amount: o.grandTotal,
            status: o.status,
            date: o.createdAt,
            items: (o.items ?? []).map((i: any) => i.productName)
          }))
        ),
        catchError(() => of([]))
      ),
    });
  }

  private getAdminContext(): Observable<any> {
    return forkJoin({
      topStores: this.api.get<any[]>('/analytics/admin/top-stores').pipe(catchError(() => of([]))),
      topCategories: this.api.get<any[]>('/analytics/admin/top-categories').pipe(catchError(() => of([]))),
      orderStatus: this.api.get<any[]>('/analytics/admin/order-status').pipe(catchError(() => of([]))),
      monthlyRevenue: this.api.get<any[]>('/analytics/admin/monthly').pipe(catchError(() => of([]))),
    });
  }

  private getIndividualContext(): Observable<any> {
    return forkJoin({
     myOrders: this.api.get<any[]>('/profile/orders').pipe(
        map((orders: any[]) => (orders ?? [])
          .sort((a, b) => String(b.createdAt).localeCompare(String(a.createdAt)))
          .slice(0, 20)
          .map(o => ({
            id: o.id,
            status: o.status,
            amount: o.grandTotal,
            date: o.createdAt,
            items: (o.items ?? []).map((i: any) => i.productName)
          }))
        ),
        catchError(() => of([]))
      ),
      analytics: this.api.get<any>('/analytics/my').pipe(catchError(() => of({}))),
      categorySpending: this.api.get<any[]>('/analytics/my/categories').pipe(catchError(() => of([]))),
      monthlySpending: this.api.get<any[]>('/analytics/my/monthly').pipe(catchError(() => of([]))),
    });
  }
}
