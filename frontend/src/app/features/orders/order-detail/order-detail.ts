import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { EMPTY, Subscription, switchMap } from 'rxjs';
import { OrderService } from '../../../core/services/order.service';
import { OrderDTO, OrderStatus } from '../../../shared/models/order.model';

@Component({
  selector: 'app-order-detail',
  standalone: true,
  imports: [RouterLink, CommonModule],
  templateUrl: './order-detail.html',
  styleUrl: './order-detail.css',
})
export class OrderDetail implements OnInit, OnDestroy {
  private route = inject(ActivatedRoute);
  private orderService = inject(OrderService);

  order = signal<OrderDTO | null>(null);
  loading = signal(true);
  errorMessage = signal('');
  cancelLoading = signal(false);

  private sub?: Subscription;

  ngOnInit(): void {
    this.sub = this.route.paramMap
      .pipe(
        switchMap((params) => {
          this.loading.set(true);
          this.errorMessage.set('');
          const id = params.get('id');
          if (!id || Number.isNaN(Number(id))) {
            this.order.set(null);
            this.loading.set(false);
            this.errorMessage.set('Geçersiz sipariş numarası.');
            return EMPTY;
          }
          return this.orderService.getOrder(Number(id));
        })
      )
      .subscribe({
        next: (data) => {
          this.order.set(data);
          this.loading.set(false);
        },
        error: (e: { error?: { message?: string } }) => {
          this.order.set(null);
          this.loading.set(false);
          this.errorMessage.set(e?.error?.message ?? 'Sipariş yüklenemedi.');
        },
      });
  }

  ngOnDestroy(): void {
    this.sub?.unsubscribe();
  }

  formatDate(iso: string | undefined): string {
    if (!iso) return '';
    const d = new Date(iso);
    return isNaN(d.getTime()) ? iso : d.toLocaleString();
  }

  statusBadgeClass(status: OrderStatus): string {
    const map: Record<OrderStatus, string> = {
      PENDING: 'badge-warning',
      CONFIRMED: 'badge-warning',
      SHIPPED: 'badge-info',
      DELIVERED: 'badge-success',
      CANCELLED: 'badge-danger',
    };
    return map[status] ?? 'badge-info';
  }

  statusLabelTr(status: OrderStatus): string {
    const map: Record<OrderStatus, string> = {
      PENDING: 'Beklemede',
      CONFIRMED: 'Onaylandı',
      SHIPPED: 'Kargoda',
      DELIVERED: 'Teslim edildi',
      CANCELLED: 'İptal',
    };
    return map[status] ?? status;
  }

  progressWidth(status: OrderStatus): string {
    if (status === 'CANCELLED') return '0%';
    if (status === 'PENDING') return '8%';
    if (status === 'CONFIRMED') return '33%';
    if (status === 'SHIPPED') return '66%';
    if (status === 'DELIVERED') return '100%';
    return '0%';
  }

  cancelOrder(): void {
    const o = this.order();
    if (!o || o.status !== 'PENDING') return;
    this.cancelLoading.set(true);
    this.orderService.cancelOrder(o.id).subscribe({
      next: (updated) => {
        this.errorMessage.set('');
        this.order.set(updated);
        this.cancelLoading.set(false);
      },
      error: (e: { error?: { message?: string } }) => {
        this.errorMessage.set(e?.error?.message ?? 'İptal edilemedi.');
        this.cancelLoading.set(false);
      },
    });
  }
}
