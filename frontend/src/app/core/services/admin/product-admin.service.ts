import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import {
  ProductDetail, ProductImageRequest, ProductRequest, ProductSearchParams,
  ProductSummary, ProductVariantRequest,
} from '../../../shared/models';
import { ApiResponse, PageResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class ProductAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/products`;

  constructor(private readonly http: HttpClient) {}

  search(criteria: ProductSearchParams): Observable<PageResponse<ProductSummary>> {
    const params: Record<string, string | number | boolean> = {};
    if (criteria.keyword) params['keyword'] = criteria.keyword;
    if (criteria.page != null) params['page'] = criteria.page;
    if (criteria.pageSize != null) params['size'] = criteria.pageSize;
    if (criteria.sort) params['sort'] = criteria.sort;
    return this.http.get<ApiResponse<PageResponse<ProductSummary>>>(this.baseUrl, { params })
      .pipe(map((res) => res.data));
  }

  getBySlug(slug: string): Observable<ProductDetail> {
    return this.http.get<ApiResponse<ProductDetail>>(`${this.baseUrl}/${slug}`).pipe(map((res) => res.data));
  }

  create(request: ProductRequest): Observable<ProductDetail> {
    return this.http.post<ApiResponse<ProductDetail>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  update(id: number, request: ProductRequest): Observable<ProductDetail> {
    return this.http.put<ApiResponse<ProductDetail>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }

  addImage(productId: number, request: ProductImageRequest): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/${productId}/images`, request).pipe(map(() => void 0));
  }

  removeImage(productId: number, imageId: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${productId}/images/${imageId}`).pipe(map(() => void 0));
  }

  addVariant(productId: number, request: ProductVariantRequest): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/${productId}/variants`, request).pipe(map(() => void 0));
  }

  updateVariant(variantId: number, request: ProductVariantRequest): Observable<void> {
    return this.http.put<ApiResponse<void>>(`${this.baseUrl}/variants/${variantId}`, request).pipe(map(() => void 0));
  }

  removeVariant(variantId: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/variants/${variantId}`).pipe(map(() => void 0));
  }
}
