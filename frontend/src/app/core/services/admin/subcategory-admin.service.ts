import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { SubcategoryRequest, SubcategorySummary } from '../../../shared/models';
import { ApiResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class SubcategoryAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/subcategories`;

  constructor(private readonly http: HttpClient) {}

  listByCategory(categoryId: number): Observable<SubcategorySummary[]> {
    return this.http.get<ApiResponse<SubcategorySummary[]>>(`${this.baseUrl}/admin/by-category/${categoryId}`)
      .pipe(map((res) => res.data));
  }

  create(request: SubcategoryRequest): Observable<SubcategorySummary> {
    return this.http.post<ApiResponse<SubcategorySummary>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  update(id: number, request: SubcategoryRequest): Observable<SubcategorySummary> {
    return this.http.put<ApiResponse<SubcategorySummary>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }
}
