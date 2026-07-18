import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { CategoryRequest, CategorySummary } from '../../../shared/models';
import { ApiResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class CategoryAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/categories`;

  constructor(private readonly http: HttpClient) {}

  listAll(): Observable<CategorySummary[]> {
    return this.http.get<ApiResponse<CategorySummary[]>>(`${this.baseUrl}/admin/all`).pipe(map((res) => res.data));
  }

  create(request: CategoryRequest): Observable<CategorySummary> {
    return this.http.post<ApiResponse<CategorySummary>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  update(id: number, request: CategoryRequest): Observable<CategorySummary> {
    return this.http.put<ApiResponse<CategorySummary>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }
}
