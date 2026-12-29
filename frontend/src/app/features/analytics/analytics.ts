import { Component, OnInit, ElementRef, ViewChild, inject, ChangeDetectorRef } from '@angular/core';
import { RouterLink } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { Chart, registerables } from 'chart.js';
import { AnalyticsService } from '../../core/services/analytics.service';

Chart.register(...registerables);

@Component({
  selector: 'app-user-analytics',
  standalone: true,
  imports: [RouterLink, FormsModule],
  templateUrl: './analytics.html',
  styleUrl: './analytics.css'
})
export class Analytics implements OnInit {
  private analyticsService = inject(AnalyticsService);
  private cdr = inject(ChangeDetectorRef);

  @ViewChild('spendingChart') spendingChartRef!: ElementRef;
  @ViewChild('categoryChart') categoryChartRef!: ElementRef;

  selectedRange = '30d';
  stats = { totalOrders: 0, totalSpent: 0, avgOrderValue: 0 };

  private spendingChartInstance: Chart | null = null;
  private categoryChartInstance: Chart | null = null;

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
    this.analyticsService.getMyAnalytics(startDate, endDate).subscribe({
      next: (data) => {
        this.stats = {
          totalOrders: data.totalOrders ?? 0,
          totalSpent: Number(data.totalSpent ?? 0),
          avgOrderValue: data.totalOrders > 0 ? Number(data.totalSpent ?? 0) / data.totalOrders : 0,
        };
        this.cdr.detectChanges();
      },
      error: () => {}
    });
  }

  loadChartData(): void {
    const { startDate, endDate } = this.getDateRange();
    this.analyticsService.getMyMonthlySpending(startDate, endDate).subscribe({
      next: (data) => this.initSpendingChart(data),
      error: () => this.initSpendingChart([])
    });
    this.analyticsService.getMyCategorySpending(startDate, endDate).subscribe({
      next: (data) => this.initCategoryChart(data),
      error: () => this.initCategoryChart([])
    });
  }

  private initSpendingChart(data: any[]): void {
    if (!this.spendingChartRef) return;
    this.spendingChartInstance?.destroy();
    const labels = data.map(d => d.month ?? '');
    const values = data.map(d => Number(d.totalSpent ?? 0));
    this.spendingChartInstance = new Chart(this.spendingChartRef.nativeElement, {
      type: 'line',
      data: {
        labels: labels.length ? labels : ['No data'],
        datasets: [{
          label: 'Monthly Spending',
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

  private initCategoryChart(data: any[]): void {
    if (!this.categoryChartRef) return;
    this.categoryChartInstance?.destroy();
    const labels = data.map(d => d.categoryName ?? '');
    const values = data.map(d => Number(d.totalSpent ?? 0));
    this.categoryChartInstance = new Chart(this.categoryChartRef.nativeElement, {
      type: 'doughnut',
      data: {
        labels: labels.length ? labels : ['No data'],
        datasets: [{
          data: values.length ? values : [1],
          backgroundColor: ['#2563eb', '#10b981', '#f59e0b', '#8b5cf6', '#ef4444'],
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
      { label: 'Total Spent', value: '$' + this.stats.totalSpent.toFixed(2), icon: '💰', color: 'blue' },
      { label: 'Total Orders', value: String(this.stats.totalOrders), icon: '🛒', color: 'green' },
      { label: 'Avg Order Value', value: '$' + this.stats.avgOrderValue.toFixed(2), icon: '📊', color: 'purple' },
    ];
  }
}
