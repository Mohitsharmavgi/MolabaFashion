import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../../environments/environment';
import { InventoryAdjustRequest, InventoryEntry } from '../../../shared/models';
import { ApiResponse, PageResponse } from '../../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class InventoryAdminService {
  private readonly baseUrl = `${environment.apiBaseUrl}/inventory`;

  constructor(private readonly http: HttpClient) {}

  lowStock(page = 0, size = 20): Observable<PageResponse<InventoryEntry>> {
    return this.http.get<ApiResponse<PageResponse<InventoryEntry>>>(`${this.baseUrl}/low-stock`, { params: { page, size } })
      .pipe(map((res) => res.data));
  }

  getByVariant(variantId: number): Observable<InventoryEntry> {
    return this.http.get<ApiResponse<InventoryEntry>>(`${this.baseUrl}/variant/${variantId}`).pipe(map((res) => res.data));
  }

  adjust(variantId: number, request: InventoryAdjustRequest): Observable<InventoryEntry> {
    return this.http.put<ApiResponse<InventoryEntry>>(`${this.baseUrl}/variant/${variantId}/adjust`, request)
      .pipe(map((res) => res.data));
  }
}
