import { Component, OnInit, ElementRef, ViewChild, inject, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Chart, registerables } from 'chart.js';
import { AnalyticsService } from '../../../core/services/analytics.service';

Chart.register(...registerables);

@Component({
  selector: 'app-admin-analytics',
  standalone: true,
  imports: [FormsModule],
  templateUrl: './analytics.html',
  styleUrl: './analytics.css'
})
export class Analytics implements OnInit {
  private analyticsService = inject(AnalyticsService);
  private cdr = inject(ChangeDetectorRef);

  @ViewChild('revenueChart') revenueChartRef!: ElementRef;
  @ViewChild('categoryChart') categoryChartRef!: ElementRef;
  @ViewChild('storesChart') storesChartRef!: ElementRef;
  @ViewChild('statusChart') statusChartRef!: ElementRef;

  selectedRange = '30d';

  stats = { totalOrders: 0, totalRevenue: 0, totalCustomers: 0, activeStores: 0 };

  private revenueChartInstance: Chart | null = null;
  private categoryChartInstance: Chart | null = null;
  private storesChartInstance: Chart | null = null;
  private statusChartInstance: Chart | null = null;

  ngOnInit(): void {
    this.loadStats();
    setTimeout(() => this.loadChartData(), 100);
  }

  onRangeChange(): void {
    this.loadStats();
    setTimeout(() => this.loadChartData(), 100);
  }

  private getDateRange(): { startDate: string; endDate: string } {
    const end = new Date();
    const start = new Date();
    switch (this.selectedRange) {
      case '7d': start.setDate(end.getDate() - 7); break;
      case '30d': start.setDate(end.getDate() - 30); break;
      case '90d': start.setDate(end.getDate() - 90); break;
      case '1y': start.setFullYear(end.getFullYear() - 1); break;
    }
    return {
      startDate: start.toISOString().slice(0, 10),
      endDate: end.toISOString().slice(0, 10),
    };
  }

  loadStats(): void {
    const { startDate, endDate } = this.getDateRange();
    this.analyticsService.getAdminAnalytics(startDate, endDate).subscribe({
      next: (data) => {
        this.stats = {
          totalOrders: data.totalOrders ?? 0,
          totalRevenue: Number(data.totalRevenue ?? 0),
          totalCustomers: data.totalCustomers ?? 0,
          activeStores: data.activeStores ?? 0,
        };
        this.cdr.detectChanges();
      },
      error: () => {}
    });
  }

  loadChartData(): void {
    const { startDate, endDate } = this.getDateRange();
    this.analyticsService.getPlatformMonthlyRevenue(startDate, endDate).subscribe({
      next: (data) => this.initRevenueChart(data),
      error: () => this.initRevenueChart([])
    });
    this.analyticsService.getTopCategories(startDate, endDate).subscribe({
      next: (data) => this.initCategoryChart(data),
      error: () => this.initCategoryChart([])
    });
    this.analyticsService.getTopStores(startDate, endDate).subscribe({
      next: (data) => this.initStoresChart(data),
      error: () => this.initStoresChart([])
    });
    this.analyticsService.getPlatformOrderStatus(startDate, endDate).subscribe({
      next: (data) => this.initStatusChart(data),
      error: () => this.initStatusChart([])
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
          pointRadius: 3,
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: {
          x: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#8ba3cc' } },
          y: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#8ba3cc', callback: v => '$' + Number(v)/1000 + 'K' } }
        }
      }
    });
  }

  private initCategoryChart(data: any[]): void {
    if (!this.categoryChartRef) return;
    this.categoryChartInstance?.destroy();
    const labels = data.map(d => d.categoryName ?? '');
    const values = data.map(d => Number(d.revenue ?? 0));
    this.categoryChartInstance = new Chart(this.categoryChartRef.nativeElement, {
      type: 'doughnut',
      data: {
        labels: labels.length ? labels : ['No data'],
        datasets: [{
          data: values.length ? values : [1],
          backgroundColor: ['#2563eb', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#ec4899', '#6b7280'],
          borderWidth: 0,
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { position: 'bottom', labels: { color: '#8ba3cc', padding: 12, font: { size: 11 } } } }
      }
    });
  }

  private initStoresChart(data: any[]): void {
    if (!this.storesChartRef) return;
    this.storesChartInstance?.destroy();
    const labels = data.map(d => d.storeName ?? '');
    const values = data.map(d => Number(d.totalRevenue ?? 0));
    this.storesChartInstance = new Chart(this.storesChartRef.nativeElement, {
      type: 'bar',
      data: {
        labels: labels.length ? labels : ['No data'],
        datasets: [{
          label: 'Revenue',
          data: values.length ? values : [0],
          backgroundColor: 'rgba(37,99,235,0.7)',
          borderColor: '#2563eb',
          borderWidth: 1,
          borderRadius: 4,
        }]
      },
      options: {
        responsive: true,
        maintainAspectRatio: false,
        plugins: { legend: { display: false } },
        scales: {
          x: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#8ba3cc' } },
          y: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#8ba3cc' } }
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
        plugins: { legend: { position: 'bottom', labels: { color: '#8ba3cc', padding: 12, font: { size: 11 } } } }
      }
    });
  }

  get statCards() {
    return [
      { label: 'Total GMV', value: '$' + (this.stats.totalRevenue/1000).toFixed(1) + 'K', icon: '💰', color: 'purple' },
      { label: 'Total Orders', value: String(this.stats.totalOrders), icon: '🛒', color: 'blue' },
      { label: 'Total Customers', value: String(this.stats.totalCustomers), icon: '👤', color: 'green' },
      { label: 'Active Stores', value: String(this.stats.activeStores), icon: '🏪', color: 'yellow' },
    ];
  }
}
