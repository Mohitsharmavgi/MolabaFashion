export type PaymentMethod = 'COD' | 'UPI' | 'CREDIT_CARD' | 'DEBIT_CARD' | 'NET_BANKING' | 'WALLET';
export type OrderStatus =
  | 'PLACED' | 'CONFIRMED' | 'PROCESSING' | 'SHIPPED' | 'OUT_FOR_DELIVERY'
  | 'DELIVERED' | 'CANCELLED' | 'RETURNED' | 'EXCHANGED';
export type PaymentStatus = 'PENDING' | 'PAID' | 'FAILED' | 'REFUNDED' | 'PARTIALLY_REFUNDED';

export interface CheckoutRequest {
  shippingAddressId: number;
  billingAddressId?: number;
  paymentMethod: PaymentMethod;
  couponCode?: string;
  customerNotes?: string;
}

export interface OrderItem {
  id: number;
  productId: number;
  productSlug: string;
  primaryImageUrl?: string;
  productName: string;
  sku: string;
  color: string;
  size: string;
  unitPrice: number;
  quantity: number;
  gstAmount: number;
  lineTotal: number;
  itemStatus: string;
}

export interface OrderStatusHistoryEntry {
  status: string;
  remarks?: string;
  changedAt: string;
}

export interface OrderDetail {
  id: number;
  orderNumber: string;
  items: OrderItem[];
  shippingAddress: import('./address.model').Address;
  billingAddress: import('./address.model').Address;
  couponCode?: string;
  subtotal: number;
  discountAmount: number;
  shippingCharge: number;
  gstAmount: number;
  grandTotal: number;
  paymentMethod: PaymentMethod;
  paymentStatus: PaymentStatus;
  orderStatus: OrderStatus;
  trackingNumber?: string;
  courierName?: string;
  cancellationReason?: string;
  statusHistory: OrderStatusHistoryEntry[];
  placedAt: string;
  deliveredAt?: string;
  cancelledAt?: string;
}

export interface OrderSummary {
  id: number;
  orderNumber: string;
  itemCount: number;
  thumbnailUrl?: string;
  grandTotal: number;
  paymentStatus: PaymentStatus;
  orderStatus: OrderStatus;
  placedAt: string;
}

export type ReturnRequestType = 'RETURN' | 'EXCHANGE';

export interface ReturnRequestCreate {
  orderItemId: number;
  requestType: ReturnRequestType;
  reason: string;
  comments?: string;
  exchangeVariantId?: number;
}

export interface ReturnRequest {
  id: number;
  orderId: number;
  orderNumber: string;
  orderItemId: number;
  productName: string;
  requestType: ReturnRequestType;
  reason: string;
  comments?: string;
  status: string;
  refundAmount?: number;
  requestedAt: string;
  resolvedAt?: string;
}
