import { Component, OnInit, AfterViewInit, ElementRef, ViewChild, inject, ChangeDetectorRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Chart, registerables } from 'chart.js';
import { AnalyticsService } from '../../../core/services/analytics.service';
import { OrderService } from '../../../core/services/order.service';
import { OrderDTO } from '../../../shared/models/order.model';
import { forkJoin } from 'rxjs';

Chart.register(...registerables);

@Component({
  selector: 'app-corporate-dashboard',
  standalone: true,
  imports: [RouterLink, CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit, AfterViewInit {
  private analyticsService = inject(AnalyticsService);
  private orderService = inject(OrderService);
  private cdr = inject(ChangeDetectorRef);

  @ViewChild('revenueChart') revenueChartRef!: ElementRef;
  @ViewChild('statusChart') statusChartRef!: ElementRef;

  stats = {
    totalOrders: 0,
    totalRevenue: 0,
    uniqueCustomers: 0,
    avgOrderValue: 0,
  };

  recentOrders: OrderDTO[] = [];
  private revenueChartInstance: Chart | null = null;
  private statusChartInstance: Chart | null = null;
  private viewReady = false;
  private pendingRevenueData: any[] | null = null;
  private pendingStatusData: any[] | null = null;

  ngOnInit(): void {
    this.loadStats();
    this.loadRecentOrders();
    this.loadChartData();
  }

  ngAfterViewInit(): void {
    this.viewReady = true;
    if (this.pendingRevenueData !== null) {
      this.initRevenueChart(this.pendingRevenueData);
    }
    if (this.pendingStatusData !== null) {
      this.initStatusChart(this.pendingStatusData);
    }
  }

  loadStats(): void {
    this.analyticsService.getStoreAnalytics().subscribe({
      next: (data) => {
        this.stats = {
          totalOrders: data.totalOrders ?? 0,
          totalRevenue: Number(data.totalRevenue ?? 0),
          uniqueCustomers: data.uniqueCustomers ?? 0,
          avgOrderValue: Number(data.avgOrderValue ?? 0),
        };
        this.cdr.detectChanges();
      },
      error: () => {}
    });
  }

  loadRecentOrders(): void {
    this.orderService.getStoreOrders().subscribe({
      next: (data) => {
        this.recentOrders = (data ?? []).slice(0, 5);
        this.cdr.detectChanges();
      },
      error: () => {}
    });
  }

  loadChartData(): void {
    this.analyticsService.getStoreOrderStatus().subscribe({

      next: (data) => {
        if (this.viewReady) {
          this.initStatusChart(data);
        } else {
          this.pendingStatusData = data;
        }
      },
      error: () => {
        if (this.viewReady) this.initStatusChart([]);
        else this.pendingStatusData = [];
      }
    });

   this.analyticsService.getStoreMonthlyRevenue().subscribe({
      next: (data) => {
        if (this.viewReady) {
          this.initRevenueChart(data);
        } else {
          this.pendingRevenueData = data;
        }
      },
      error: () => {
        if (this.viewReady) this.initRevenueChart([]);
        else this.pendingRevenueData = [];
      }
    });
  }

  private initRevenueChart(data: any[]): void {
    if (!this.revenueChartRef) return;
    this.revenueChartInstance?.destroy();
    const labels = data.map(d => d.month ?? '');
    const values = data.map(d => Number(d.totalRevenue ?? 0));
    this.revenueChartInstance = new Chart(this.revenueChartRef.nativeElement, {
      type: 'line',
      data: {
        labels: labels.length ? labels : ['No data'],
        datasets: [{
          label: 'Revenue',
          data: values.length ? values : [0],
          borderColor: '#2563eb',
          backgroundColor: 'rgba(37,99,235,0.1)',
          borderWidth: 2,
          fill: true,
          tension: 0.4,
          pointBackgroundColor: '#2563eb',
          pointRadius: 4,
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: {
          x: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#8ba3cc' } },
          y: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#8ba3cc', callback: v => '$' + v } }
        }
      }
    });
  }

  private initStatusChart(data: any[]): void {
    if (!this.statusChartRef) return;
    this.statusChartInstance?.destroy();
    const labels = data.map(d => d.status ?? '');
    const values = data.map(d => Number(d.count ?? 0));
    this.statusChartInstance = new Chart(this.statusChartRef.nativeElement, {
      type: 'doughnut',
      data: {
        labels: labels.length ? labels : ['No data'],
        datasets: [{
          data: values.length ? values : [1],
          backgroundColor: ['#10b981', '#38bdf8', '#2563eb', '#f59e0b', '#ef4444'],
          borderWidth: 0,
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: {
          legend: { position: 'bottom', labels: { color: '#8ba3cc', padding: 16, font: { size: 12 } } }
        }
      }
    });
  }

  statusBadgeClass(status: string): string {
    const map: Record<string, string> = {
      PENDING: 'badge-warning',
      CONFIRMED: 'badge-warning',
      SHIPPED: 'badge-info',
      DELIVERED: 'badge-success',
      CANCELLED: 'badge-danger',
    };
    return map[status] ?? 'badge-info';
  }

  get statCards() {
    return [
      { label: 'Total Revenue', value: '$' + this.stats.totalRevenue.toFixed(0), icon: '💰', color: 'purple' },
      { label: 'Total Orders', value: String(this.stats.totalOrders), icon: '🛒', color: 'blue' },
      { label: 'Customers', value: String(this.stats.uniqueCustomers), icon: '👥', color: 'green' },
      { label: 'Avg Order Value', value: '$' + this.stats.avgOrderValue.toFixed(2), icon: '📊', color: 'yellow' },
    ];
  }
}
