import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Address, AddressRequest } from '../../shared/models';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class AddressService {
  private readonly baseUrl = `${environment.apiBaseUrl}/users/me/addresses`;

  constructor(private readonly http: HttpClient) {}

  list(): Observable<Address[]> {
    return this.http.get<ApiResponse<Address[]>>(this.baseUrl).pipe(map((res) => res.data));
  }

  get(id: number): Observable<Address> {
    return this.http.get<ApiResponse<Address>>(`${this.baseUrl}/${id}`).pipe(map((res) => res.data));
  }

  create(request: AddressRequest): Observable<Address> {
    return this.http.post<ApiResponse<Address>>(this.baseUrl, request).pipe(map((res) => res.data));
  }

  update(id: number, request: AddressRequest): Observable<Address> {
    return this.http.put<ApiResponse<Address>>(`${this.baseUrl}/${id}`, request).pipe(map((res) => res.data));
  }

  delete(id: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${id}`).pipe(map(() => void 0));
  }

  setDefault(id: number): Observable<Address> {
    return this.http.put<ApiResponse<Address>>(`${this.baseUrl}/${id}/default`, {}).pipe(map((res) => res.data));
  }
}
