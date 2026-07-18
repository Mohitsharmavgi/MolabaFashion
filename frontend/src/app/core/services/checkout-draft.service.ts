import { Injectable, signal } from '@angular/core';

/** Holds the coupon code chosen on the Cart page across the Cart → Checkout navigation. */
@Injectable({ providedIn: 'root' })
export class CheckoutDraftService {
  readonly couponCode = signal<string | null>(null);

  setCoupon(code: string | null): void {
    this.couponCode.set(code);
  }

  clear(): void {
    this.couponCode.set(null);
  }
}
