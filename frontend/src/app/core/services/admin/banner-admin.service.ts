import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { Banner } from '../../../shared/models';
import { ApiResponse } from '../../models/api-response.model';

export interface BannerAdminRequest {
  title: string;
  subtitle?: string;
  imageUrl: string;
  linkUrl?: string;
  position: string;
  displayOrder: number;
  active: boolean;
  startDate?: string;
  endDate?: string;
}

@Injectable({ providedIn: 'root' })
export class BannerAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/banners`;

  constructor(private readonly http: HttpClient) {}

  listAll(): Observable<Banner[]> {
    return this.http.get<ApiResponse<Banner[]>>(`${this.baseUrl}/admin/all`).pipe(map((res) => res.data));
  }

  create(request: BannerAdminRequest): Observable<Banner> {
    return this.http.post<ApiResponse<Banner>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  update(id: number, request: BannerAdminRequest): Observable<Banner> {
    return this.http.put<ApiResponse<Banner>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }
}
