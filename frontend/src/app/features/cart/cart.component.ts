import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { Router, RouterLink } from '@angular/router';
import { CartService } from '../../core/services/cart.service';
import { CheckoutDraftService } from '../../core/services/checkout-draft.service';
import { CouponService } from '../../core/services/coupon.service';
import { ToastService } from '../../core/services/toast.service';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { QuantitySelectorComponent } from '../../shared/components/quantity-selector/quantity-selector.component';
import { CouponValidationResponse } from '../../shared/models';

@Component({
  selector: 'app-cart',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterLink,
    MatButtonModule, MatIconModule, MatFormFieldModule, MatInputModule,
    QuantitySelectorComponent, EmptyStateComponent,
  ],
  templateUrl: './cart.component.html',
  styleUrl: './cart.component.scss',
})
export class CartComponent implements OnInit {
  private readonly cartService = inject(CartService);
  private readonly couponService = inject(CouponService);
  private readonly checkoutDraft = inject(CheckoutDraftService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);

  readonly cart = this.cartService.cart;
  readonly loading = signal(true);
  readonly couponResult = signal<CouponValidationResponse | null>(null);
  readonly validatingCoupon = signal(false);
  couponCode = '';

  ngOnInit(): void {
    this.refresh();
  }

  private refresh(): void {
    this.loading.set(true);
    this.cartService.refresh().subscribe({
      next: () => this.loading.set(false),
      error: () => this.loading.set(false),
    });
  }

  updateQuantity(itemId: number, quantity: number): void {
    this.cartService.updateQuantity(itemId, quantity).subscribe();
  }

  removeItem(itemId: number): void {
    this.cartService.removeItem(itemId).subscribe(() => this.toast.info('Item removed from cart'));
  }

  saveForLater(itemId: number): void {
    this.cartService.saveForLater(itemId).subscribe();
  }

  moveToCart(itemId: number): void {
    this.cartService.moveToCart(itemId).subscribe();
  }

  applyCoupon(): void {
    const code = this.couponCode.trim();
    const subtotal = this.cart()?.subtotal ?? 0;
    if (!code || subtotal <= 0) {
      return;
    }
    this.validatingCoupon.set(true);
    this.couponService.validate(code, subtotal).subscribe({
      next: (result) => {
        this.couponResult.set(result);
        this.checkoutDraft.setCoupon(result.code);
        this.toast.success(`Coupon applied! You saved ₹${result.discountAmount}`);
        this.validatingCoupon.set(false);
      },
      error: () => this.validatingCoupon.set(false),
    });
  }

  removeCoupon(): void {
    this.couponResult.set(null);
    this.couponCode = '';
    this.checkoutDraft.clear();
  }

  proceedToCheckout(): void {
    this.router.navigate(['/checkout']);
  }
}
