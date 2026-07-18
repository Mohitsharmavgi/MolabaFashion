import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { CouponValidationResponse } from '../../shared/models';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class CouponService {
  private readonly baseUrl = `${environment.apiBaseUrl}/coupons`;

  constructor(private readonly http: HttpClient) {}

  validate(code: string, cartSubtotal: number): Observable<CouponValidationResponse> {
    return this.http.post<ApiResponse<CouponValidationResponse>>(`${this.baseUrl}/validate`, { code, cartSubtotal })
      .pipe(map((res) => res.data));
  }
}
