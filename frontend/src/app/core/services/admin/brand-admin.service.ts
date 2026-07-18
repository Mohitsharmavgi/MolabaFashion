import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { BrandRequest, BrandSummary } from '../../../shared/models';
import { ApiResponse, PageResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class BrandAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/brands`;

  constructor(private readonly http: HttpClient) {}

  listAll(search?: string, page = 0, size = 50): Observable<PageResponse<BrandSummary>> {
    return this.http.get<ApiResponse<PageResponse<BrandSummary>>>(`${this.baseUrl}/admin/all`, {
      params: search ? { search, page, size } : { page, size },
    }).pipe(map((res) => res.data));
  }

  create(request: BrandRequest): Observable<BrandSummary> {
    return this.http.post<ApiResponse<BrandSummary>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  update(id: number, request: BrandRequest): Observable<BrandSummary> {
    return this.http.put<ApiResponse<BrandSummary>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }
}
