import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  CheckoutRequest, OrderDetail, OrderSummary, ReturnRequest, ReturnRequestCreate,
} from '../../shared/models';
import { ApiResponse, PageResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class OrderService {
  private readonly baseUrl = `${environment.apiBaseUrl}/orders`;

  constructor(private readonly http: HttpClient) {}

  checkout(request: CheckoutRequest): Observable<OrderDetail> {
    return this.http.post<ApiResponse<OrderDetail>>(`${this.baseUrl}/checkout`, request).pipe(map((res) => res.data));
  }

  myOrders(page = 0, size = 10): Observable<PageResponse<OrderSummary>> {
    return this.http.get<ApiResponse<PageResponse<OrderSummary>>>(`${this.baseUrl}/me`, { params: { page, size } })
      .pipe(map((res) => res.data));
  }

  getMyOrder(id: number): Observable<OrderDetail> {
    return this.http.get<ApiResponse<OrderDetail>>(`${this.baseUrl}/me/${id}`).pipe(map((res) => res.data));
  }

  downloadInvoice(id: number): Observable<Blob> {
    return this.http.get(`${this.baseUrl}/me/${id}/invoice`, { responseType: 'blob' });
  }

  cancel(id: number, reason: string): Observable<OrderDetail> {
    return this.http.post<ApiResponse<OrderDetail>>(`${this.baseUrl}/me/${id}/cancel`, { reason }).pipe(map((res) => res.data));
  }

  track(orderNumber: string, phone: string): Observable<OrderDetail> {
    return this.http.get<ApiResponse<OrderDetail>>(`${this.baseUrl}/track`, { params: { orderNumber, phone } })
      .pipe(map((res) => res.data));
  }

  requestReturn(request: ReturnRequestCreate): Observable<ReturnRequest> {
    return this.http.post<ApiResponse<ReturnRequest>>(`${this.baseUrl}/returns`, request).pipe(map((res) => res.data));
  }
}
