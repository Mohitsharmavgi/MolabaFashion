import { OrderStatus } from './order.model';

export interface OrderStatusUpdateRequest {
  orderStatus: OrderStatus;
  trackingNumber?: string;
  courierName?: string;
  remarks?: string;
}

export interface ReturnRequestStatusUpdateRequest {
  status: string;
  refundAmount?: number;
}

export interface AdminReturnRequest {
  id: number;
  orderId: number;
  orderNumber: string;
  orderItemId: number;
  productName: string;
  requestType: string;
  reason: string;
  comments?: string;
  status: string;
  refundAmount?: number;
  requestedAt: string;
  resolvedAt?: string;
}
