import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { DashboardSummary, MonthlySalesPoint, RecentOrder, TopProduct } from '../../../shared/models';
import { ApiResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class DashboardAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/dashboard`;

  constructor(private readonly http: HttpClient) {}

  getSummary(): Observable<DashboardSummary> {
    return this.http.get<ApiResponse<DashboardSummary>>(`${this.baseUrl}/summary`).pipe(map((res) => res.data));
  }

  getMonthlySales(months = 12): Observable<MonthlySalesPoint[]> {
    return this.http.get<ApiResponse<MonthlySalesPoint[]>>(`${this.baseUrl}/monthly-sales`, { params: { months } })
      .pipe(map((res) => res.data));
  }

  getTopProducts(limit = 10): Observable<TopProduct[]> {
    return this.http.get<ApiResponse<TopProduct[]>>(`${this.baseUrl}/top-products`, { params: { limit } })
      .pipe(map((res) => res.data));
  }

  getRecentOrders(): Observable<RecentOrder[]> {
    return this.http.get<ApiResponse<RecentOrder[]>>(`${this.baseUrl}/recent-orders`).pipe(map((res) => res.data));
  }
}
