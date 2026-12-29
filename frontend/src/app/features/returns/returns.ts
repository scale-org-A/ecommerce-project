import { Component, OnDestroy, OnInit, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Subscription } from 'rxjs';
import { ReturnService } from '../../core/services/return.service';
import { OrderService } from '../../core/services/order.service';
import { ReturnDTO } from '../../shared/models/return.model';
import { OrderDTO } from '../../shared/models/order.model';
import { CommonModule } from '@angular/common';

@Component({
  selector: 'app-returns',
  standalone: true,
  imports: [RouterLink, FormsModule, CommonModule],
  templateUrl: './returns.html',
  styleUrl: './returns.css',
})
export class Returns implements OnInit, OnDestroy {
  private returnService = inject(ReturnService);
  private orderService = inject(OrderService);
  private route = inject(ActivatedRoute);

  showCreateModal = signal(false);
  selectedOrderId = signal<string>('');
  reason = signal('');
  returns = signal<ReturnDTO[]>([]);
  /** İade için uygun: yalnızca teslim edilmiş siparişler (backend kuralı) */
  eligibleOrders = signal<OrderDTO[]>([]);
  loading = signal(true);
  submitLoading = signal(false);
  errorMessage = signal('');
  listError = signal('');

  private qpSub?: Subscription;

  ngOnInit(): void {
    this.loadData();
    this.qpSub = this.route.queryParamMap.subscribe((q) => {
      const oid = q.get('orderId');
      if (oid) {
        this.selectedOrderId.set(oid);
        this.showCreateModal.set(true);
      }
    });
  }

  ngOnDestroy(): void {
    this.qpSub?.unsubscribe();
  }

  private loadData(): void {
  this.loading.set(true);
  this.listError.set('');
  this.returnService.getMyReturns().subscribe({
    next: (rows) => {
      this.returns.set(rows ?? []);
      const activeReturnOrderIds = new Set(
        (rows ?? [])
          .filter(r => r.status === 'PENDING' || r.status === 'APPROVED')
          .map(r => r.order?.id)
          .filter(Boolean)
      );
      this.orderService.getProfileOrders().subscribe({
        next: (orders) => {
          const eligible = (orders ?? []).filter(
            o => o.status === 'DELIVERED' && !activeReturnOrderIds.has(o.id)
          );
          this.eligibleOrders.set(eligible);
          this.loading.set(false);
        },
        error: () => {
          this.eligibleOrders.set([]);
          this.loading.set(false);
        },
      });
    },
    error: (e: { error?: { message?: string } }) => {
      this.listError.set(e?.error?.message ?? 'Could not load returns.');
      this.loading.set(false);
    },
  });

}

  openModal(): void {
    this.errorMessage.set('');
    this.showCreateModal.set(true);
  }

  closeModal(): void {
    this.showCreateModal.set(false);
  }

  formatRequestedAt(iso: string | undefined): string {
    if (!iso) return '';
    const d = new Date(iso);
    return isNaN(d.getTime()) ? iso : d.toLocaleString();
  }

  returnOrderLabel(o: OrderDTO): string {
    return `#${o.id} — £${o.grandTotal.toFixed(2)} · ${o.storeName}`;
  }

  statusBadgeClass(status: string): string {
    const map: Record<string, string> = {
      PENDING: 'badge-warning',
      APPROVED: 'badge-success',
      REJECTED: 'badge-danger',
      REFUNDED: 'badge-info',
    };
    return map[status] ?? 'badge-info';
  }

  statusLabel(status: string): string {
    const map: Record<string, string> = {
      PENDING: 'Beklemede',
      APPROVED: 'Onaylandı',
      REJECTED: 'Reddedildi',
      REFUNDED: 'İade edildi',
    };
    return map[status] ?? status;
  }

  submitReturn(): void {
    const oid = this.selectedOrderId();
    const r = this.reason().trim();
    if (!oid || !r) return;
    this.submitLoading.set(true);
    this.errorMessage.set('');
    this.returnService.createReturn(Number(oid), r).subscribe({
      next: () => {
        this.submitLoading.set(false);
        this.showCreateModal.set(false);
        this.selectedOrderId.set('');
        this.reason.set('');
        this.loadData();
      },
      error: (e: { error?: { message?: string } }) => {
        this.errorMessage.set(e?.error?.message ?? 'İade talebi gönderilemedi.');
        this.submitLoading.set(false);
      },
    });
  }
}
