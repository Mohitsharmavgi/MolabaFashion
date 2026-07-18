import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Banner, BannerPosition } from '../../shared/models';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class BannerService {
  private readonly baseUrl = `${environment.apiBaseUrl}/banners`;

  constructor(private readonly http: HttpClient) {}

  listByPosition(position: BannerPosition): Observable<Banner[]> {
    return this.http.get<ApiResponse<Banner[]>>(`${this.baseUrl}/${position}`).pipe(map((res) => res.data));
  }
}
