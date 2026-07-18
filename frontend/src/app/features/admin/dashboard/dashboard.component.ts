import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { ChartConfiguration } from 'chart.js';
import { BaseChartDirective } from 'ng2-charts';
import { DashboardAdminService } from '../../../core/services/admin/dashboard-admin.service';
import { DashboardSummary, MonthlySalesPoint, RecentOrder, TopProduct } from '../../../shared/models';

@Component({
  selector: 'app-admin-dashboard',
  standalone: true,
  imports: [CommonModule, RouterLink, BaseChartDirective],
  templateUrl: './dashboard.component.html',
  styleUrl: './dashboard.component.scss',
})
export class DashboardComponent implements OnInit {
  private readonly dashboardService = inject(DashboardAdminService);

  readonly summary = signal<DashboardSummary | null>(null);
  readonly topProducts = signal<TopProduct[]>([]);
  readonly recentOrders = signal<RecentOrder[]>([]);
  readonly loading = signal(true);

  readonly chartType = 'line' as const;
  readonly chartData = signal<ChartConfiguration<'line'>['data']>({ labels: [], datasets: [] });
  readonly chartOptions: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    scales: {
      y: { beginAtZero: true, position: 'left', title: { display: true, text: 'Revenue (₹)' } },
      y1: { beginAtZero: true, position: 'right', title: { display: true, text: 'Orders' }, grid: { drawOnChartArea: false } },
    },
  };

  ngOnInit(): void {
    this.dashboardService.getSummary().subscribe((summary) => this.summary.set(summary));
    this.dashboardService.getTopProducts(5).subscribe((products) => this.topProducts.set(products));
    this.dashboardService.getRecentOrders().subscribe((orders) => this.recentOrders.set(orders));
    this.dashboardService.getMonthlySales(12).subscribe((points) => {
      this.chartData.set(this.buildChartData(points));
      this.loading.set(false);
    });
  }

  private buildChartData(points: MonthlySalesPoint[]): ChartConfiguration<'line'>['data'] {
    return {
      labels: points.map((p) => p.month),
      datasets: [
        {
          label: 'Revenue (₹)',
          data: points.map((p) => p.revenue),
          borderColor: '#7d1935',
          backgroundColor: 'rgba(125, 25, 53, 0.1)',
          tension: 0.3,
          fill: true,
        },
        {
          label: 'Orders',
          data: points.map((p) => p.orderCount),
          borderColor: '#c98a2e',
          backgroundColor: 'rgba(201, 138, 46, 0.1)',
          tension: 0.3,
          yAxisID: 'y1',
        },
      ],
    };
  }
}
