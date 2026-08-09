import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Observable, map } from 'rxjs';
import { environment } from '../../../environments/environment';
import { PaymentVerifyRequest, RazorpayOrderResponse, UserSummary } from '../../shared/models';
import { ApiResponse } from '../models/api-response.model';

declare global {
  interface Window {
    Razorpay: new (options: Record<string, unknown>) => { open: () => void };
  }
}

const RAZORPAY_SCRIPT_URL = 'https://checkout.razorpay.com/v1/checkout.js';

@Injectable({ providedIn: 'root' })
export class PaymentService {
  private readonly baseUrl = `${environment.apiBaseUrl}/payments`;
  private scriptPromise: Promise<void> | null = null;

  constructor(private readonly http: HttpClient) {}

  createGatewayOrder(orderId: number): Observable<RazorpayOrderResponse> {
    return this.http.post<ApiResponse<RazorpayOrderResponse>>(`${this.baseUrl}/orders/${orderId}`, {})
      .pipe(map((res) => res.data));
  }

  verifyPayment(orderId: number, request: PaymentVerifyRequest): Observable<void> {
    return this.http.post<ApiResponse<void>>(`${this.baseUrl}/orders/${orderId}/verify`, request).pipe(map(() => void 0));
  }

  private loadScript(): Promise<void> {
    if (this.scriptPromise) {
      return this.scriptPromise;
    }
    this.scriptPromise = new Promise((resolve, reject) => {
      if (window.Razorpay) {
        resolve();
        return;
      }
      const script = document.createElement('script');
      script.src = RAZORPAY_SCRIPT_URL;
      script.onload = () => resolve();
      script.onerror = () => reject(new Error('Failed to load Razorpay checkout script'));
      document.body.appendChild(script);
    });
    return this.scriptPromise;
  }

  /** Opens the Razorpay Checkout widget; resolves with the verify request payload on success. */
  async openCheckout(order: RazorpayOrderResponse, user: UserSummary | null): Promise<PaymentVerifyRequest> {
    await this.loadScript();

    return new Promise((resolve, reject) => {
      const razorpay = new window.Razorpay({
        key: order.razorpayKeyId,
        amount: order.amountInPaise,
        currency: order.currency,
        name: 'Molaba Fashion',
        description: `Order #${order.orderNumber}`,
        order_id: order.razorpayOrderId,
        prefill: {
          name: user?.fullName ?? '',
          email: user?.email ?? '',
        },
        theme: { color: '#7d1935' },
        handler: (response: { razorpay_order_id: string; razorpay_payment_id: string; razorpay_signature: string }) => {
          resolve({
            razorpayOrderId: response.razorpay_order_id,
            razorpayPaymentId: response.razorpay_payment_id,
            razorpaySignature: response.razorpay_signature,
          });
        },
        modal: {
          ondismiss: () => reject(new Error('Payment cancelled')),
        },
      });
      razorpay.open();
    });
  }
}
