export interface WishlistItem {
  wishlistId: number;
  productId: number;
  name: string;
  slug: string;
  primaryImageUrl?: string;
  basePrice: number;
  discountedPrice: number;
  avgRating: number;
  inStock: boolean;
  addedAt: string;
}
