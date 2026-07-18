import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';

export interface CmsPage {
  id: number;
  slug: string;
  title: string;
  content: string;
  metaTitle?: string;
  metaDescription?: string;
  published: boolean;
}

@Injectable({ providedIn: 'root' })
export class CmsService {
  private readonly baseUrl = `${environment.apiBaseUrl}/cms`;

  constructor(private readonly http: HttpClient) {}

  getBySlug(slug: string): Observable<CmsPage> {
    return this.http.get<ApiResponse<CmsPage>>(`${this.baseUrl}/${slug}`).pipe(map((res) => res.data));
  }
}
