import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { ChartConfiguration } from 'chart.js';
import { BaseChartDirective } from 'ng2-charts';
import { DashboardAdminService } from '../../../core/services/admin/dashboard-admin.service';
import { DashboardSummary, MonthlySalesPoint, TopProduct } from '../../../shared/models';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CommonModule, BaseChartDirective],
  templateUrl: './reports.component.html',
  styleUrl: './reports.component.scss',
})
export class ReportsComponent implements OnInit {
  private readonly dashboardService = inject(DashboardAdminService);

  readonly summary = signal<DashboardSummary | null>(null);
  readonly topProducts = signal<TopProduct[]>([]);
  readonly loading = signal(true);

  readonly salesChartType = 'line' as const;
  readonly salesChartData = signal<ChartConfiguration<'line'>['data']>({ labels: [], datasets: [] });
  readonly salesChartOptions: ChartConfiguration<'line'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    scales: { y: { beginAtZero: true } },
  };

  readonly productsChartType = 'bar' as const;
  readonly productsChartData = signal<ChartConfiguration<'bar'>['data']>({ labels: [], datasets: [] });
  readonly productsChartOptions: ChartConfiguration<'bar'>['options'] = {
    responsive: true,
    maintainAspectRatio: false,
    indexAxis: 'y',
    scales: { x: { beginAtZero: true } },
  };

  ngOnInit(): void {
    this.dashboardService.getSummary().subscribe((summary) => this.summary.set(summary));

    this.dashboardService.getMonthlySales(12).subscribe((points) => {
      this.salesChartData.set(this.buildSalesChart(points));
      this.loading.set(false);
    });

    this.dashboardService.getTopProducts(10).subscribe((products) => {
      this.topProducts.set(products);
      this.productsChartData.set(this.buildProductsChart(products));
    });
  }

  private buildSalesChart(points: MonthlySalesPoint[]): ChartConfiguration<'line'>['data'] {
    return {
      labels: points.map((p) => p.month),
      datasets: [{
        label: 'Revenue (₹)',
        data: points.map((p) => p.revenue),
        borderColor: '#7d1935',
        backgroundColor: 'rgba(125, 25, 53, 0.1)',
        tension: 0.3,
        fill: true,
      }],
    };
  }

  private buildProductsChart(products: TopProduct[]): ChartConfiguration<'bar'>['data'] {
    return {
      labels: products.map((p) => p.name),
      datasets: [{
        label: 'Units Sold',
        data: products.map((p) => p.totalSold),
        backgroundColor: '#c98a2e',
      }],
    };
  }
}
