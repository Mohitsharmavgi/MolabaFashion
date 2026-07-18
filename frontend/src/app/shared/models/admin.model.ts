export interface DashboardSummary {
  totalRevenue: number;
  totalOrders: number;
  totalCustomers: number;
  totalProducts: number;
  lowStockCount: number;
}

export interface MonthlySalesPoint {
  month: string;
  orderCount: number;
  revenue: number;
}

export interface TopProduct {
  productId: number;
  name: string;
  slug: string;
  totalSold: number;
}

export interface RecentOrder {
  orderId: number;
  orderNumber: string;
  customerName: string;
  grandTotal: number;
  orderStatus: string;
  placedAt: string;
}

export interface AuditLogEntry {
  id: number;
  userId?: number;
  action: string;
  entityType: string;
  entityId?: number;
  oldValueJson?: string;
  newValueJson?: string;
  ipAddress?: string;
  createdAt: string;
}
