import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  AdminReturnRequest, OrderDetail, OrderStatusUpdateRequest, OrderSummary, ReturnRequestStatusUpdateRequest,
} from '../../../shared/models';
import { ApiResponse, PageResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class OrderAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/orders`;

  constructor(private readonly http: HttpClient) {}

  search(page = 0, size = 20): Observable<PageResponse<OrderSummary>> {
    return this.http.get<ApiResponse<PageResponse<OrderSummary>>>(`${this.baseUrl}/admin`, { params: { page, size } })
      .pipe(map((res) => res.data));
  }

  getById(id: number): Observable<OrderDetail> {
    return this.http.get<ApiResponse<OrderDetail>>(`${this.baseUrl}/admin/${id}`).pipe(map((res) => res.data));
  }

  updateStatus(id: number, request: OrderStatusUpdateRequest): Observable<OrderDetail> {
    return this.http.put<ApiResponse<OrderDetail>>(`${this.baseUrl}/admin/${id}/status`, request).pipe(map((res) => res.data));
  }

  searchReturnRequests(page = 0, size = 20): Observable<PageResponse<AdminReturnRequest>> {
    return this.http.get<ApiResponse<PageResponse<AdminReturnRequest>>>(`${this.baseUrl}/admin/returns`, { params: { page, size } })
      .pipe(map((res) => res.data));
  }

  updateReturnRequestStatus(id: number, request: ReturnRequestStatusUpdateRequest): Observable<AdminReturnRequest> {
    return this.http.put<ApiResponse<AdminReturnRequest>>(`${this.baseUrl}/admin/returns/${id}/status`, request)
      .pipe(map((res) => res.data));
  }
}
