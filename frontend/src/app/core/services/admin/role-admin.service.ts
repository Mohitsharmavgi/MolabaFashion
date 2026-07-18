import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { PermissionEntry, RoleEntry, RoleUpdateRequest } from '../../../shared/models';
import { ApiResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class RoleAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/roles`;

  constructor(private readonly http: HttpClient) {}

  listRoles(): Observable<RoleEntry[]> {
    return this.http.get<ApiResponse<RoleEntry[]>>(this.baseUrl).pipe(map((res) => res.data));
  }

  listPermissions(): Observable<PermissionEntry[]> {
    return this.http.get<ApiResponse<PermissionEntry[]>>(`${this.baseUrl}/permissions`).pipe(map((res) => res.data));
  }

  create(request: RoleUpdateRequest): Observable<RoleEntry> {
    return this.http.post<ApiResponse<RoleEntry>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  update(id: number, request: RoleUpdateRequest): Observable<RoleEntry> {
    return this.http.put<ApiResponse<RoleEntry>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }
}
