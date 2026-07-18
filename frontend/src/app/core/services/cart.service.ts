import { HttpClient } from '@angular/common/http';
import { Injectable, computed, signal } from '@angular/core';
import { Observable, map, tap } from 'rxjs';
import { environment } from '../../../environments/environment';
import { Cart } from '../../shared/models';
import { ApiResponse } from '../models/api-response.model';

@Injectable({ providedIn: 'root' })
export class CartService {
  private readonly baseUrl = `${environment.apiBaseUrl}/cart`;

  private readonly cartSignal = signal<Cart | null>(null);

  readonly cart = this.cartSignal.asReadonly();
  readonly itemCount = computed(() => this.cartSignal()?.totalItems ?? 0);

  constructor(private readonly http: HttpClient) {}

  refresh(): Observable<Cart> {
    return this.http.get<ApiResponse<Cart>>(this.baseUrl).pipe(map((res) => res.data), tap((cart) => this.cartSignal.set(cart)));
  }

  addItem(productVariantId: number, quantity = 1): Observable<Cart> {
    return this.http.post<ApiResponse<Cart>>(`${this.baseUrl}/items`, { productVariantId, quantity })
      .pipe(map((res) => res.data), tap((cart) => this.cartSignal.set(cart)));
  }

  updateQuantity(itemId: number, quantity: number): Observable<Cart> {
    return this.http.put<ApiResponse<Cart>>(`${this.baseUrl}/items/${itemId}`, { quantity })
      .pipe(map((res) => res.data), tap((cart) => this.cartSignal.set(cart)));
  }

  removeItem(itemId: number): Observable<Cart> {
    return this.http.delete<ApiResponse<Cart>>(`${this.baseUrl}/items/${itemId}`)
      .pipe(map((res) => res.data), tap((cart) => this.cartSignal.set(cart)));
  }

  saveForLater(itemId: number): Observable<Cart> {
    return this.http.put<ApiResponse<Cart>>(`${this.baseUrl}/items/${itemId}/save-for-later`, {})
      .pipe(map((res) => res.data), tap((cart) => this.cartSignal.set(cart)));
  }

  moveToCart(itemId: number): Observable<Cart> {
    return this.http.put<ApiResponse<Cart>>(`${this.baseUrl}/items/${itemId}/move-to-cart`, {})
      .pipe(map((res) => res.data), tap((cart) => this.cartSignal.set(cart)));
  }

  clearLocal(): void {
    this.cartSignal.set(null);
  }
}
