import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { OrderService } from '../../../core/services/order.service';
import { OrderDTO, OrderStatus } from '../../../shared/models/order.model';
import { SafeDatePipe } from '../../../core/pipes/safe-date.pipe';

@Component({
  selector: 'app-order-list',
  standalone: true,
  imports: [RouterLink, FormsModule, CommonModule, SafeDatePipe],
  templateUrl: './order-list.html',
  styleUrl: './order-list.css'
})
export class OrderList implements OnInit {
  private orderService = inject(OrderService);

  selectedStatus = '';
  selectedDate = '';
  searchTerm = '';

  orders = signal<OrderDTO[]>([]);
  loading = signal(true);
  error = signal('');

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading.set(true);
    this.error.set('');
    this.orderService.getProfileOrders().subscribe({
      next: (data) => {
        this.orders.set(data ?? []);
        this.loading.set(false);
      },
      error: () => {
        this.error.set('Failed to load orders.');
        this.loading.set(false);
      },
    });
  }

  get filteredOrders(): OrderDTO[] {
    return this.orders().filter((o) => {
      const matchStatus = !this.selectedStatus || o.status === this.selectedStatus;
      const created = Array.isArray(o.createdAt)
        ? `${o.createdAt[0]}-${String(o.createdAt[1]).padStart(2,'0')}-${String(o.createdAt[2]).padStart(2,'0')}`
        : (o.createdAt?.slice(0, 10) ?? '');
      const matchDate = !this.selectedDate || created >= this.selectedDate;
      const q = this.searchTerm.trim().toLowerCase();
      const matchSearch =
        !q ||
        String(o.id).includes(q) ||
        (o.storeName ?? '').toLowerCase().includes(q);
      return matchStatus && matchDate && matchSearch;
    });
  }

  clearFilters(): void {
    this.selectedStatus = '';
    this.selectedDate = '';
    this.searchTerm = '';
  }

  sortBy = 'date-desc';

get sortedOrders(): OrderDTO[] {
  const filtered = this.filteredOrders;
  return [...filtered].sort((a, b) => {
    switch (this.sortBy) {
      case 'id-asc': return a.id - b.id;
      case 'id-desc': return b.id - a.id;
      case 'amount-asc': return Number(a.grandTotal) - Number(b.grandTotal);
      case 'amount-desc': return Number(b.grandTotal) - Number(a.grandTotal);
      case 'date-asc': return String(a.createdAt ?? '').localeCompare(String(b.createdAt ?? ''));
      case 'date-desc': return String(b.createdAt ?? '').localeCompare(String(a.createdAt ?? ''));
      default: return 0;
    }
  });
}

  orderTitle(o: OrderDTO): string {
    return `#${o.id}`;
  }

  itemCount(o: OrderDTO): number {
    return o.items?.length ?? 0;
  }

  formatAmount(o: OrderDTO): string {
    const n = Number(o.grandTotal);
    return new Intl.NumberFormat('en-GB', { style: 'currency', currency: 'GBP' }).format(n);
  }

  statusLabel(status: OrderStatus): string {
    const labels: Record<OrderStatus, string> = {
      PENDING: 'Pending',
      CONFIRMED: 'Confirmed',
      SHIPPED: 'Shipped',
      DELIVERED: 'Delivered',
      CANCELLED: 'Cancelled',
    };
    return labels[status] ?? status;
  }

  statusClass(status: OrderStatus): string {
    const map: Record<OrderStatus, string> = {
      PENDING: 'badge-warning',
      CONFIRMED: 'badge-warning',
      SHIPPED: 'badge-info',
      DELIVERED: 'badge-success',
      CANCELLED: 'badge-danger',
    };
    return map[status] ?? 'badge-secondary';
  }

  getProgressWidth(status: OrderStatus): string {
    if (status === 'CONFIRMED') return '33%';
    if (status === 'SHIPPED') return '66%';
    if (status === 'DELIVERED') return '100%';
    if (status === 'PENDING') return '10%';
    return '0%';
  }
}
