export interface CartItem {
  itemId: number;
  productId: number;
  productName: string;
  slug: string;
  primaryImageUrl?: string;
  variantId: number;
  color: string;
  size: string;
  unitPrice: number;
  quantity: number;
  lineTotal: number;
  availableQuantity: number;
  inStock: boolean;
  savedForLater: boolean;
}

export interface Cart {
  items: CartItem[];
  savedForLater: CartItem[];
  totalItems: number;
  subtotal: number;
}
