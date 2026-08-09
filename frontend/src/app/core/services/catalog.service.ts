import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import {
  BrandSummary,
  CategorySummary,
  ProductDetail,
  ProductSearchParams,
  ProductSummary,
  SubcategorySummary,
} from '../../shared/models';
import { ApiResponse, PageResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class CatalogService {
  private readonly baseUrl = environment.apiBaseUrl;

  constructor(private readonly http: HttpClient) {}

  getMegaMenu(): Observable<CategorySummary[]> {
    return this.http.get<ApiResponse<CategorySummary[]>>(`${this.baseUrl}/categories`).pipe(map((res) => res.data));
  }

  getCategoryBySlug(slug: string): Observable<CategorySummary> {
    return this.http.get<ApiResponse<CategorySummary>>(`${this.baseUrl}/categories/${slug}`).pipe(map((res) => res.data));
  }

  getSubcategoriesByCategoryId(categoryId: number): Observable<SubcategorySummary[]> {
    return this.http.get<ApiResponse<SubcategorySummary[]>>(`${this.baseUrl}/subcategories`, {
      params: { categoryId },
    }).pipe(map((res) => res.data));
  }

  getBrands(search?: string): Observable<PageResponse<BrandSummary>> {
    let params = new HttpParams().set('size', 100);
    if (search) {
      params = params.set('search', search);
    }
    return this.http.get<ApiResponse<PageResponse<BrandSummary>>>(`${this.baseUrl}/brands`, { params })
      .pipe(map((res) => res.data));
  }

  searchProducts(criteria: ProductSearchParams): Observable<PageResponse<ProductSummary>> {
    let params = new HttpParams();
    if (criteria.category) params = params.set('category', criteria.category);
    if (criteria.subcategory) params = params.set('subcategory', criteria.subcategory);
    if (criteria.brand) params = params.set('brand', criteria.brand);
    if (criteria.gender) params = params.set('gender', criteria.gender);
    if (criteria.minPrice != null) params = params.set('minPrice', criteria.minPrice);
    if (criteria.maxPrice != null) params = params.set('maxPrice', criteria.maxPrice);
    if (criteria.color) params = params.set('color', criteria.color);
    if (criteria.size) params = params.set('variantSize', criteria.size);
    if (criteria.minRating != null) params = params.set('minRating', criteria.minRating);
    if (criteria.keyword) params = params.set('keyword', criteria.keyword);
    if (criteria.featured != null) params = params.set('featured', criteria.featured);
    if (criteria.trending != null) params = params.set('trending', criteria.trending);
    if (criteria.newArrival != null) params = params.set('newArrival', criteria.newArrival);
    if (criteria.bestSeller != null) params = params.set('bestSeller', criteria.bestSeller);
    if (criteria.festivalSpecial != null) params = params.set('festivalSpecial', criteria.festivalSpecial);
    if (criteria.page != null) params = params.set('page', criteria.page);
    if (criteria.pageSize != null) params = params.set('size', criteria.pageSize);
    if (criteria.sort) params = params.set('sort', criteria.sort);

    return this.http.get<ApiResponse<PageResponse<ProductSummary>>>(`${this.baseUrl}/products`, { params })
      .pipe(map((res) => res.data));
  }

  getProductBySlug(slug: string): Observable<ProductDetail> {
    return this.http.get<ApiResponse<ProductDetail>>(`${this.baseUrl}/products/${slug}`).pipe(map((res) => res.data));
  }
}
