import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { AdminCoupon, CouponAdminRequest } from '../../../shared/models';
import { ApiResponse, PageResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class CouponAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/coupons`;

  constructor(private readonly http: HttpClient) {}

  search(keyword?: string, page = 0, size = 20): Observable<PageResponse<AdminCoupon>> {
    const params: Record<string, string | number> = { page, size };
    if (keyword) params['search'] = keyword;
    return this.http.get<ApiResponse<PageResponse<AdminCoupon>>>(this.baseUrl, { params }).pipe(map((res) => res.data));
  }

  create(request: CouponAdminRequest): Observable<AdminCoupon> {
    return this.http.post<ApiResponse<AdminCoupon>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  update(id: number, request: CouponAdminRequest): Observable<AdminCoupon> {
    return this.http.put<ApiResponse<AdminCoupon>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }
}
