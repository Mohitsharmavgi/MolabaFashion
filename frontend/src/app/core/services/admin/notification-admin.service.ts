import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../models/api-response.model';

export interface NotificationBroadcastRequest {
  title: string;
  message: string;
  type: string;
}

@Injectable({ providedIn: 'root' })
export class NotificationAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/notifications`;

  constructor(private readonly http: HttpClient) {}

  broadcast(request: NotificationBroadcastRequest): Observable<string> {
    return this.http.post<ApiResponse<string>>(`${this.baseUrl}/broadcast`, request).pipe(map((res) => res.message));
  }
}
