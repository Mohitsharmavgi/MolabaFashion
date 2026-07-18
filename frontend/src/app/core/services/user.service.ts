import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ChangePasswordRequest, UserProfile, UserProfileUpdateRequest } from '../../shared/models';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class UserService {
  private readonly baseUrl = `${environment.apiBaseUrl}/users/me`;

  constructor(private readonly http: HttpClient) {}

  getProfile(): Observable<UserProfile> {
    return this.http.get<ApiResponse<UserProfile>>(this.baseUrl).pipe(map((res) => res.data));
  }

  updateProfile(request: UserProfileUpdateRequest): Observable<UserProfile> {
    return this.http.put<ApiResponse<UserProfile>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  changePassword(request: ChangePasswordRequest): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/change-password`, request).pipe(map(() => void 0));
  }
}
