import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../models/api-response.model';
import { CmsPage } from '../cms.service';

export interface CmsPageAdminRequest {
  slug: string;
  title: string;
  content: string;
  metaTitle?: string;
  metaDescription?: string;
  published: boolean;
}

@Injectable({ providedIn: 'root' })
export class CmsAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/cms`;

  constructor(private readonly http: HttpClient) {}

  listAll(): Observable<CmsPage[]> {
    return this.http.get<ApiResponse<CmsPage[]>>(`${this.baseUrl}/admin/all`).pipe(map((res) => res.data));
  }

  create(request: CmsPageAdminRequest): Observable<CmsPage> {
    return this.http.post<ApiResponse<CmsPage>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  update(id: number, request: CmsPageAdminRequest): Observable<CmsPage> {
    return this.http.put<ApiResponse<CmsPage>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }
}
