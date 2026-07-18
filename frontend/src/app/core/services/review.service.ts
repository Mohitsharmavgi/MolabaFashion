import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Review, ReviewCreateRequest } from '../../shared/models';
import { ApiResponse, PageResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class ReviewService {
  private readonly baseUrl = `${environment.apiBaseUrl}/reviews`;

  constructor(private readonly http: HttpClient) {}

  listForProduct(productId: number, page = 0, size = 10): Observable<PageResponse<Review>> {
    return this.http.get<ApiResponse<PageResponse<Review>>>(`${this.baseUrl}/product/${productId}`, {
      params: { page, size },
    }).pipe(map((res) => res.data));
  }

  create(request: ReviewCreateRequest): Observable<Review> {
    return this.http.post<ApiResponse<Review>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  toggleLike(reviewId: number): Observable<Review> {
    return this.http.post<ApiResponse<Review>>(`${this.baseUrl}/${reviewId}/like`, {}).pipe(map((res) => res.data));
  }

  report(reviewId: number, reason: string): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/${reviewId}/report`, { reason }).pipe(map(() => void 0));
  }
}
