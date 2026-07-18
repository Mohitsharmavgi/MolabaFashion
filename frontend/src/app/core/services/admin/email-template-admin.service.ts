import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { ApiResponse } from '../../models/api-response.model';

export interface EmailTemplate {
  id: number;
  code: string;
  subject: string;
  bodyHtml: string;
  active: boolean;
}

export interface EmailTemplateRequest {
  code: string;
  subject: string;
  bodyHtml: string;
  active: boolean;
}

@Injectable({ providedIn: 'root' })
export class EmailTemplateAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/email-templates`;

  constructor(private readonly http: HttpClient) {}

  listAll(): Observable<EmailTemplate[]> {
    return this.http.get<ApiResponse<EmailTemplate[]>>(this.baseUrl).pipe(map((res) => res.data));
  }

  create(request: EmailTemplateRequest): Observable<EmailTemplate> {
    return this.http.post<ApiResponse<EmailTemplate>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  update(id: number, request: EmailTemplateRequest): Observable<EmailTemplate> {
    return this.http.put<ApiResponse<EmailTemplate>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }
}
