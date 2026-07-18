import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatRadioModule } from '@angular/material/radio';
import { Router, RouterLink } from '@angular/router';
import { AddressService } from '../../core/services/address.service';
import { AuthService } from '../../core/services/auth.service';
import { CartService } from '../../core/services/cart.service';
import { CheckoutDraftService } from '../../core/services/checkout-draft.service';
import { OrderService } from '../../core/services/order.service';
import { PaymentService } from '../../core/services/payment.service';
import { ToastService } from '../../core/services/toast.service';
import { Address, AddressRequest, PaymentMethod } from '../../shared/models';

@Component({
  selector: 'app-checkout',
  standalone: true,
  imports: [
    CommonModule, FormsModule, ReactiveFormsModule, RouterLink,
    MatButtonModule, MatIconModule, MatRadioModule, MatFormFieldModule, MatInputModule,
  ],
  templateUrl: './checkout.component.html',
  styleUrl: './checkout.component.scss',
})
export class CheckoutComponent implements OnInit {
  private readonly addressService = inject(AddressService);
  private readonly orderService = inject(OrderService);
  private readonly paymentService = inject(PaymentService);
  private readonly toast = inject(ToastService);
  private readonly router = inject(Router);
  private readonly fb = inject(FormBuilder);
  readonly cartService = inject(CartService);
  readonly authService = inject(AuthService);
  readonly checkoutDraft = inject(CheckoutDraftService);

  readonly addresses = signal<Address[]>([]);
  readonly loading = signal(true);
  readonly placingOrder = signal(false);
  readonly showNewAddressForm = signal(false);
  readonly savingAddress = signal(false);

  selectedShippingId: number | null = null;
  selectedBillingId: number | null = null;
  billingSameAsShipping = true;
  paymentMethod: PaymentMethod = 'COD';
  customerNotes = '';

  readonly addressForm = this.fb.group({
    fullName: ['', Validators.required],
    phone: ['', [Validators.required, Validators.pattern(/^[6-9]\d{9}$/)]],
    addressLine1: ['', Validators.required],
    addressLine2: [''],
    landmark: [''],
    city: ['', Validators.required],
    state: ['', Validators.required],
    postalCode: ['', [Validators.required, Validators.pattern(/^\d{6}$/)]],
    isDefault: [false],
  });

  ngOnInit(): void {
    this.cartService.refresh().subscribe();
    this.loadAddresses();
  }

  private loadAddresses(): void {
    this.loading.set(true);
    this.addressService.list().subscribe({
      next: (addresses) => {
        this.addresses.set(addresses);
        const defaultAddress = addresses.find((a) => a.isDefault) ?? addresses[0];
        if (defaultAddress) {
          this.selectedShippingId = defaultAddress.id;
          this.selectedBillingId = defaultAddress.id;
        } else {
          this.showNewAddressForm.set(true);
        }
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  saveNewAddress(): void {
    if (this.addressForm.invalid) {
      this.addressForm.markAllAsTouched();
      return;
    }
    this.savingAddress.set(true);
    const value = this.addressForm.getRawValue();
    const request: AddressRequest = {
      fullName: value.fullName!,
      phone: value.phone!,
      addressLine1: value.addressLine1!,
      addressLine2: value.addressLine2 || undefined,
      landmark: value.landmark || undefined,
      city: value.city!,
      state: value.state!,
      postalCode: value.postalCode!,
      country: 'India',
      addressType: 'BOTH',
      isDefault: !!value.isDefault,
    };
    this.addressService.create(request).subscribe({
      next: (address) => {
        this.addresses.update((list) => [address, ...list]);
        this.selectedShippingId = address.id;
        this.selectedBillingId = address.id;
        this.showNewAddressForm.set(false);
        this.savingAddress.set(false);
        this.addressForm.reset({ isDefault: false });
      },
      error: () => this.savingAddress.set(false),
    });
  }

  placeOrder(): void {
    if (!this.selectedShippingId) {
      this.toast.error('Please select a shipping address');
      return;
    }

    this.placingOrder.set(true);
    this.orderService.checkout({
      shippingAddressId: this.selectedShippingId,
      billingAddressId: this.billingSameAsShipping ? undefined : (this.selectedBillingId ?? undefined),
      paymentMethod: this.paymentMethod,
      couponCode: this.checkoutDraft.couponCode() ?? undefined,
      customerNotes: this.customerNotes || undefined,
    }).subscribe({
      next: (order) => {
        this.checkoutDraft.clear();
        if (this.paymentMethod === 'COD') {
          this.placingOrder.set(false);
          this.router.navigate(['/order-success', order.id]);
          return;
        }
        this.startOnlinePayment(order.id);
      },
      error: () => this.placingOrder.set(false),
    });
  }

  private startOnlinePayment(orderId: number): void {
    this.paymentService.createGatewayOrder(orderId).subscribe({
      next: async (gatewayOrder) => {
        try {
          const verifyRequest = await this.paymentService.openCheckout(gatewayOrder, this.authService.currentUser());
          this.paymentService.verifyPayment(orderId, verifyRequest).subscribe({
            next: () => {
              this.placingOrder.set(false);
              this.router.navigate(['/order-success', orderId]);
            },
            error: () => {
              this.placingOrder.set(false);
              this.toast.error('Payment verification failed. Please retry from My Orders.');
              this.router.navigate(['/account/orders']);
            },
          });
        } catch {
          this.placingOrder.set(false);
          this.toast.info('Payment cancelled. You can retry from My Orders.');
          this.router.navigate(['/account/orders']);
        }
      },
      error: () => this.placingOrder.set(false),
    });
  }
}
