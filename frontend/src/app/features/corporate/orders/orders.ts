import { Component, OnInit, signal, inject, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { OrderService } from '../../../core/services/order.service';
import { OrderDTO } from '../../../shared/models/order.model';

@Component({
  selector: 'app-orders',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './orders.html',
  styleUrl: './orders.css'
})
export class Orders implements OnInit {
  private orderService = inject(OrderService);
  private cdr = inject(ChangeDetectorRef);

  orders = signal<OrderDTO[]>([]);
  loading = signal(false);
  selectedStatus = '';
  sortBy = 'date-desc';

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading.set(true);
    this.orderService.getStoreOrders().subscribe({
      next: (data) => {
        this.orders.set(data);
        this.loading.set(false);
        this.cdr.detectChanges();
      },
      error: () => this.loading.set(false)
    });
  }

  get filteredOrders(): OrderDTO[] {
    const list = this.selectedStatus
      ? this.orders().filter(o => o.status === this.selectedStatus)
      : this.orders();
    return [...list].sort((a, b) => {
      switch (this.sortBy) {
        case 'id-asc':      return a.id - b.id;
        case 'id-desc':     return b.id - a.id;
        case 'amount-asc':  return Number(a.grandTotal) - Number(b.grandTotal);
        case 'amount-desc': return Number(b.grandTotal) - Number(a.grandTotal);
        case 'date-asc':    return String(a.createdAt ?? '').localeCompare(String(b.createdAt ?? ''));
        case 'date-desc':   return String(b.createdAt ?? '').localeCompare(String(a.createdAt ?? ''));
        default: return 0;
      }
    });
  }

  updateStatus(id: number, status: string): void {
    this.orderService.updateOrderStatus(id, status as any).subscribe({
      next: () => this.loadOrders(),
      error: () => {}
    });
  }

  getNextStatuses(currentStatus: string): string[] {
    const flow: Record<string, string[]> = {
      'PENDING': ['CONFIRMED', 'CANCELLED'],
      'CONFIRMED': ['SHIPPED', 'CANCELLED'],
      'SHIPPED': ['DELIVERED'],
      'DELIVERED': [],
      'CANCELLED': [],
    };
    return flow[currentStatus] ?? [];
  }
}
