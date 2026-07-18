import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../models/api-response.model';

export interface SystemSetting {
  id: number;
  settingKey: string;
  settingValue?: string;
  description?: string;
  updatedAt: string;
}

export interface SettingUpsertRequest {
  settingKey: string;
  settingValue?: string;
  description?: string;
}

@Injectable({ providedIn: 'root' })
export class SettingsAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/settings`;

  constructor(private readonly http: HttpClient) {}

  listAll(): Observable<SystemSetting[]> {
    return this.http.get<ApiResponse<SystemSetting[]>>(this.baseUrl).pipe(map((res) => res.data));
  }

  upsert(request: SettingUpsertRequest): Observable<SystemSetting> {
    return this.http.post<ApiResponse<SystemSetting>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }
}
