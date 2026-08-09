import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { ApiResponse } from '../models/api-response.model';

export interface FileUploadResponse {
  fileName: string;
  url: string;
  contentType: string;
  sizeBytes: number;
}

@Injectable({ providedIn: 'root' })
export class ImageUploadService {
  constructor(private readonly http: HttpClient) {}

  upload(file: File, subfolder: string): Observable<FileUploadResponse> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http
      .post<ApiResponse<FileUploadResponse>>(`${environment.apiBaseUrl}/files/${subfolder}/upload`, formData)
      .pipe(map((res) => res.data));
  }
}
