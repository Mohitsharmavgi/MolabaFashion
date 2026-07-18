import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { AdminUserSummary, AdminUserUpdateRequest } from '../../../shared/models';
import { ApiResponse, PageResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class UserAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/admin/users`;

  constructor(private readonly http: HttpClient) {}

  search(role?: string, keyword?: string, page = 0, size = 20): Observable<PageResponse<AdminUserSummary>> {
    const params: Record<string, string | number> = { page, size };
    if (role) params['role'] = role;
    if (keyword) params['search'] = keyword;
    return this.http.get<ApiResponse<PageResponse<AdminUserSummary>>>(this.baseUrl, { params })
      .pipe(map((res) => res.data));
  }

  getById(id: number): Observable<AdminUserSummary> {
    return this.http.get<ApiResponse<AdminUserSummary>>(`${this.baseUrl}/${id}`).pipe(map((res) => res.data));
  }

  update(id: number, request: AdminUserUpdateRequest): Observable<AdminUserSummary> {
    return this.http.put<ApiResponse<AdminUserSummary>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }
}
