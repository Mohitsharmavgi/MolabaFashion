import { HttpClient } from '@angular/common/http';
import { Injectable, signal } from '@angular/core';
import { Observable, map, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { AppNotification } from '../../shared/models';
import { ApiResponse, PageResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class NotificationService {
  private readonly baseUrl = `${environment.apiBaseUrl}/notifications`;

  readonly unreadCount = signal(0);

  constructor(private readonly http: HttpClient) {}

  list(page = 0, size = 20): Observable<PageResponse<AppNotification>> {
    return this.http.get<ApiResponse<PageResponse<AppNotification>>>(`${this.baseUrl}/me`, { params: { page, size } })
      .pipe(map((res) => res.data));
  }

  refreshUnreadCount(): Observable<number> {
    return this.http.get<ApiResponse<number>>(`${this.baseUrl}/me/unread-count`)
      .pipe(map((res) => res.data), tap((count) => this.unreadCount.set(count)));
  }

  markRead(id: number): Observable<AppNotification> {
    return this.http.put<ApiResponse<AppNotification>>(`${this.baseUrl}/me/${id}/read`, {})
      .pipe(map((res) => res.data), tap(() => this.unreadCount.update((c) => Math.max(0, c - 1))));
  }

  markAllRead(): Observable<void> {
    return this.http.put<ApiResponse<void>>(`${this.baseUrl}/me/read-all`, {})
      .pipe(map(() => void 0), tap(() => this.unreadCount.set(0)));
  }
}
