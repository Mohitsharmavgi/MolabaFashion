export type DiscountType = 'PERCENTAGE' | 'FLAT';

export interface AdminCoupon {
  id: number;
  code: string;
  description?: string;
  discountType: DiscountType;
  discountValue: number;
  minOrderAmount: number;
  maxDiscountAmount?: number;
  usageLimit?: number;
  usedCount: number;
  perUserLimit: number;
  validFrom: string;
  validTo: string;
  active: boolean;
}

export interface CouponAdminRequest {
  code: string;
  description?: string;
  discountType: DiscountType;
  discountValue: number;
  minOrderAmount: number;
  maxDiscountAmount?: number;
  usageLimit?: number;
  perUserLimit: number;
  validFrom: string;
  validTo: string;
  active: boolean;
}
