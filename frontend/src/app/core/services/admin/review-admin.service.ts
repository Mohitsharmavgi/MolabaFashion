import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { Review } from '../../../shared/models';
import { ApiResponse, PageResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class ReviewAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/reviews`;

  constructor(private readonly http: HttpClient) {}

  search(page = 0, size = 20): Observable<PageResponse<Review>> {
    return this.http.get<ApiResponse<PageResponse<Review>>>(`${this.baseUrl}/admin`, { params: { page, size } })
      .pipe(map((res) => res.data));
  }

  setApproved(id: number, approved: boolean): Observable<Review> {
    return this.http.put<ApiResponse<Review>>(`${this.baseUrl}/admin/${id}/approve`, {}, { params: { approved } })
      .pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/admin/${id}`).pipe(map(() => void 0));
  }
}
