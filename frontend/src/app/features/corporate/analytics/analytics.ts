import { Component, OnInit, ElementRef, ViewChild, inject, ChangeDetectorRef } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { Chart, registerables } from 'chart.js';
import { AnalyticsService } from '../../../core/services/analytics.service';
import html2canvas from 'html2canvas';
import jsPDF from 'jspdf';

Chart.register(...registerables);

@Component({
  selector: 'app-analytics',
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
  @ViewChild('topProductsChart') topProductsChartRef!: ElementRef;
  @ViewChild('ratingChart') ratingChartRef!: ElementRef;

  selectedRange = '30d';

  stats = { totalOrders: 0, totalRevenue: 0, uniqueCustomers: 0, avgOrderValue: 0 };

  private revenueChartInstance: Chart | null = null;
  private categoryChartInstance: Chart | null = null;
  private topProductsChartInstance: Chart | null = null;
  private ratingChartInstance: Chart | null = null;
  private revenueData: any[] = [];
  private categoryData: any[] = [];
  private topProductsData: any[] = [];
  private ratingData: any[] = [];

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
    this.analyticsService.getStoreAnalytics(startDate, endDate).subscribe({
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

  loadChartData(): void {
    const { startDate, endDate } = this.getDateRange();
    this.analyticsService.getStoreMonthlyRevenue(startDate, endDate).subscribe({
      next: (data) => { this.revenueData = data; this.initRevenueChart(data); },
      error: () => { this.revenueData = []; this.initRevenueChart([]); }
    });
    this.analyticsService.getStoreCategoryRevenue(startDate, endDate).subscribe({
      next: (data) => { this.categoryData = data; this.initCategoryChart(data); },
      error: () => { this.categoryData = []; this.initCategoryChart([]); }
    });
    this.analyticsService.getTopProducts(startDate, endDate).subscribe({
      next: (data) => { this.topProductsData = data; this.initTopProductsChart(data); },
      error: () => { this.topProductsData = []; this.initTopProductsChart([]); }
    });
    this.analyticsService.getStoreRatingDistribution().subscribe({
      next: (data) => { this.ratingData = data; this.initRatingChart(data); },
      error: () => { this.ratingData = []; this.initRatingChart([]); }
    });
  }

  exportReport(): void {
    const pdf = new jsPDF('p', 'mm', 'a4');
    const pageWidth = pdf.internal.pageSize.getWidth();
    const pageHeight = pdf.internal.pageSize.getHeight();
    let y = 20;

    const checkPage = (needed: number) => {
      if (y + needed > pageHeight - 15) { pdf.addPage(); y = 20; }
    };

    // Title
    pdf.setFontSize(20);
    pdf.setTextColor(40, 40, 40);
    pdf.text('Analytics Report', pageWidth / 2, y, { align: 'center' });
    y += 8;
    pdf.setFontSize(10);
    pdf.setTextColor(100, 100, 100);
    pdf.text(`Generated: ${new Date().toLocaleDateString('en-GB')} | Range: ${this.selectedRange}`, pageWidth / 2, y, { align: 'center' });
    y += 10;
    pdf.setDrawColor(200, 200, 200);
    pdf.line(15, y, pageWidth - 15, y);
    y += 10;

    // Summary
    pdf.setFontSize(14); pdf.setTextColor(40, 40, 40);
    pdf.text('Summary', 15, y); y += 8;
    const stats = [
      ['Total Revenue', '$' + this.stats.totalRevenue.toFixed(2)],
      ['Total Orders', String(this.stats.totalOrders)],
      ['Customers', String(this.stats.uniqueCustomers)],
      ['Avg Order Value', '$' + this.stats.avgOrderValue.toFixed(2)],
    ];
    pdf.setFontSize(11);
    stats.forEach(([label, value]) => {
      checkPage(7);
      pdf.setTextColor(80, 80, 80); pdf.text(label + ':', 20, y);
      pdf.setTextColor(40, 40, 40); pdf.text(value, 90, y);
      y += 7;
    });

    y += 5; pdf.line(15, y, pageWidth - 15, y); y += 10;

    // Revenue Trend
    if (this.revenueData.length > 0) {
      checkPage(10);
      pdf.setFontSize(14); pdf.setTextColor(40, 40, 40);
      pdf.text('Monthly Revenue Trend', 15, y); y += 8;
      pdf.setFontSize(10);
      pdf.setTextColor(60, 60, 60);
      pdf.text('Month', 20, y); pdf.text('Revenue', 80, y); y += 6;
      pdf.setDrawColor(220, 220, 220); pdf.line(20, y, pageWidth - 15, y); y += 4;
      this.revenueData.forEach(d => {
        checkPage(6);
        pdf.setTextColor(80, 80, 80); pdf.text(d.month ?? '', 20, y);
        pdf.setTextColor(40, 40, 40); pdf.text('$' + Number(d.totalRevenue ?? 0).toFixed(2), 80, y);
        y += 6;
      });
      y += 5; pdf.line(15, y, pageWidth - 15, y); y += 10;
    }

    // Top Products
    if (this.topProductsData.length > 0) {
      checkPage(10);
      pdf.setFontSize(14); pdf.setTextColor(40, 40, 40);
      pdf.text('Top Products by Revenue', 15, y); y += 8;
      pdf.setFontSize(10);
      pdf.setTextColor(60, 60, 60);
      pdf.text('Product', 20, y); pdf.text('Revenue', 150, y); y += 6;
      pdf.setDrawColor(220, 220, 220); pdf.line(20, y, pageWidth - 15, y); y += 4;
      this.topProductsData.forEach((d, i) => {
        checkPage(6);
        const name = String(d.name ?? '').substring(0, 60);
        pdf.setTextColor(80, 80, 80); pdf.text(`${i + 1}. ${name}`, 20, y);
        pdf.setTextColor(40, 40, 40); pdf.text('$' + Number(d.revenue ?? 0).toFixed(2), 150, y);
        y += 6;
      });
      y += 5; pdf.line(15, y, pageWidth - 15, y); y += 10;
    }

    // Sales by Category
    if (this.categoryData.length > 0) {
      checkPage(10);
      pdf.setFontSize(14); pdf.setTextColor(40, 40, 40);
      pdf.text('Sales by Category', 15, y); y += 8;
      pdf.setFontSize(10);
      pdf.setTextColor(60, 60, 60);
      pdf.text('Category', 20, y); pdf.text('Revenue', 100, y); y += 6;
      pdf.setDrawColor(220, 220, 220); pdf.line(20, y, pageWidth - 15, y); y += 4;
      this.categoryData.forEach(d => {
        checkPage(6);
        pdf.setTextColor(80, 80, 80); pdf.text(d.categoryName ?? '', 20, y);
        pdf.setTextColor(40, 40, 40); pdf.text('$' + Number(d.revenue ?? 0).toFixed(2), 100, y);
        y += 6;
      });
      y += 5; pdf.line(15, y, pageWidth - 15, y); y += 10;
    }

    // Rating Distribution
    if (this.ratingData.length > 0) {
      checkPage(10);
      pdf.setFontSize(14); pdf.setTextColor(40, 40, 40);
      pdf.text('Rating Distribution', 15, y); y += 8;
      pdf.setFontSize(10);
      pdf.setTextColor(60, 60, 60);
      pdf.text('Stars', 20, y); pdf.text('Count', 60, y); y += 6;
      pdf.setDrawColor(220, 220, 220); pdf.line(20, y, pageWidth - 15, y); y += 4;
      this.ratingData.forEach(d => {
        checkPage(6);
        pdf.setTextColor(80, 80, 80); pdf.text(String(d.starRating) + ' ★', 20, y);
        pdf.setTextColor(40, 40, 40); pdf.text(String(d.count ?? 0), 60, y);
        y += 6;
      });
    }

    pdf.save('analytics-report.pdf');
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
          y: { grid: { color: 'rgba(255,255,255,0.05)' }, ticks: { color: '#8ba3cc', callback: v => '$' + v } }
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
          backgroundColor: ['#2563eb', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6', '#6b7280'],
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

  private initTopProductsChart(data: any[]): void {
    if (!this.topProductsChartRef) return;
    this.topProductsChartInstance?.destroy();
    const labels = data.map(d => d.name ?? '');
    const values = data.map(d => Number(d.revenue ?? 0));
    this.topProductsChartInstance = new Chart(this.topProductsChartRef.nativeElement, {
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
        indexAxis: 'y',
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

  private initRatingChart(data: any[]): void {
    if (!this.ratingChartRef) return;
    this.ratingChartInstance?.destroy();
    const labels = data.map(d => d.starRating + '★');
    const values = data.map(d => Number(d.count ?? 0));
    this.ratingChartInstance = new Chart(this.ratingChartRef.nativeElement, {
      type: 'bar',
      data: {
        labels: labels.length ? labels : ['No data'],
        datasets: [{
          label: 'Reviews',
          data: values.length ? values : [0],
          backgroundColor: ['#10b981', '#2563eb', '#f59e0b', '#f97316', '#ef4444'],
          borderWidth: 0,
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

  get statCards() {
    return [
      { label: 'Total Revenue', value: '$' + this.stats.totalRevenue.toFixed(0), icon: '💰', color: 'purple' },
      { label: 'Total Orders', value: String(this.stats.totalOrders), icon: '🛒', color: 'blue' },
      { label: 'Customers', value: String(this.stats.uniqueCustomers), icon: '👥', color: 'green' },
      { label: 'Avg Order Value', value: '$' + this.stats.avgOrderValue.toFixed(2), icon: '📊', color: 'yellow' },
    ];
  }
}
