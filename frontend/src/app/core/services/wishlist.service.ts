import { HttpClient } from '@angular/common/http';
import { Injectable, computed, signal } from '@angular/core';
import { Observable, map, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { WishlistItem } from '../../shared/models';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class WishlistService {
  private readonly baseUrl = `${environment.apiBaseUrl}/users/me/wishlist`;

  private readonly itemsSignal = signal<WishlistItem[]>([]);

  readonly items = this.itemsSignal.asReadonly();
  readonly count = computed(() => this.itemsSignal().length);

  constructor(private readonly http: HttpClient) {}

  refresh(): Observable<WishlistItem[]> {
    return this.http.get<ApiResponse<WishlistItem[]>>(this.baseUrl)
      .pipe(map((res) => res.data), tap((items) => this.itemsSignal.set(items)));
  }

  isWishlisted(productId: number): boolean {
    return this.itemsSignal().some((item) => item.productId === productId);
  }

  add(productId: number): Observable<WishlistItem> {
    return this.http.post<ApiResponse<WishlistItem>>(`${this.baseUrl}/${productId}`, {}).pipe(
      map((res) => res.data),
      tap((item) => this.itemsSignal.update((items) => [item, ...items])),
    );
  }

  remove(productId: number): Observable<void> {
    return this.http.delete<ApiResponse<void>>(`${this.baseUrl}/${productId}`).pipe(
      map(() => void 0),
      tap(() => this.itemsSignal.update((items) => items.filter((item) => item.productId !== productId))),
    );
  }

  toggle(productId: number): Observable<unknown> {
    return this.isWishlisted(productId) ? this.remove(productId) : this.add(productId);
  }

  clearLocal(): void {
    this.itemsSignal.set([]);
  }
}
