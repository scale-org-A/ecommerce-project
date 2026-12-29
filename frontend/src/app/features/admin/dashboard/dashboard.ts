import { Component, OnInit, AfterViewInit, ElementRef, ViewChild, inject, ChangeDetectorRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import { CommonModule } from '@angular/common';
import { Chart, registerables } from 'chart.js';
import { AnalyticsService } from '../../../core/services/analytics.service';
import { AdminService } from '../../../core/services/admin.service';
import { SafeDatePipe } from '../../../core/pipes/safe-date.pipe';
Chart.register(...registerables);

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [RouterLink, CommonModule, SafeDatePipe],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit, AfterViewInit {
  private analyticsService = inject(AnalyticsService);
  private adminService = inject(AdminService);
  private cdr = inject(ChangeDetectorRef);

  @ViewChild('revenueChart') revenueChartRef!: ElementRef;
  @ViewChild('storesChart') storesChartRef!: ElementRef;
  @ViewChild('categoryChart') categoryChartRef!: ElementRef;

  stats = {
    totalOrders: 0,
    totalRevenue: 0,
    totalCustomers: 0,
    activeStores: 0,
  };

  recentUsers: any[] = [];
  private revenueChartInstance: Chart | null = null;
  private storesChartInstance: Chart | null = null;
  private categoryChartInstance: Chart | null = null;

  private viewReady = false;
  private pendingRevenue: any[] | null = null;
  private pendingStores: any[] | null = null;
  private pendingCategories: any[] | null = null;

  ngOnInit(): void {
    this.loadStats();
    this.loadRecentUsers();
    this.loadChartData();
  }

  ngAfterViewInit(): void {
    this.viewReady = true;
    if (this.pendingRevenue !== null) this.initRevenueChart(this.pendingRevenue);
    if (this.pendingStores !== null) this.initStoresChart(this.pendingStores);
    if (this.pendingCategories !== null) this.initCategoryChart(this.pendingCategories);
  }

  loadStats(): void {
    this.analyticsService.getAdminAnalytics().subscribe({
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

  loadRecentUsers(): void {
    this.adminService.getAllUsers().subscribe({
      next: (data) => {
        this.recentUsers = (data ?? []).slice(0, 5);
        this.cdr.detectChanges();
      },
      error: () => {}
    });
  }

  loadChartData(): void {
    this.analyticsService.getPlatformMonthlyRevenue().subscribe({
      next: (data) => { if (this.viewReady) this.initRevenueChart(data); else this.pendingRevenue = data; },
      error: () => { if (this.viewReady) this.initRevenueChart([]); else this.pendingRevenue = []; }
    });
    this.analyticsService.getTopStores().subscribe({
      next: (data) => { if (this.viewReady) this.initStoresChart(data); else this.pendingStores = data; },
      error: () => { if (this.viewReady) this.initStoresChart([]); else this.pendingStores = []; }
    });
    this.analyticsService.getTopCategories().subscribe({
      next: (data) => { if (this.viewReady) this.initCategoryChart(data); else this.pendingCategories = data; },
      error: () => { if (this.viewReady) this.initCategoryChart([]); else this.pendingCategories = []; }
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

  get statCards() {
    return [
      { label: 'Total Users', value: String(this.stats.totalCustomers), icon: '👤', color: 'blue' },
      { label: 'Active Stores', value: String(this.stats.activeStores), icon: '🏪', color: 'green' },
      { label: 'Total Orders', value: String(this.stats.totalOrders), icon: '🛒', color: 'purple' },
      { label: 'Platform Revenue', value: '$' + (this.stats.totalRevenue/1000).toFixed(1) + 'K', icon: '💰', color: 'yellow' },
    ];
  }
}
