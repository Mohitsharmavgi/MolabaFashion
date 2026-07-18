export interface SubcategorySummary {
  id: number;
  categoryId: number;
  categoryName: string;
  name: string;
  slug: string;
  description?: string;
  imageUrl?: string;
  displayOrder: number;
  active: boolean;
}

export interface CategorySummary {
  id: number;
  name: string;
  slug: string;
  description?: string;
  imageUrl?: string;
  icon?: string;
  displayOrder: number;
  active: boolean;
  subcategories?: SubcategorySummary[];
}

export interface BrandSummary {
  id: number;
  name: string;
  slug: string;
  logoUrl?: string;
  description?: string;
  active: boolean;
}

export type ProductGender = 'MEN' | 'WOMEN' | 'KIDS' | 'UNISEX';

export interface ProductSummary {
  id: number;
  name: string;
  slug: string;
  primaryImageUrl?: string;
  brandName?: string;
  gender: ProductGender;
  basePrice: number;
  discountPercentage: number;
  discountedPrice: number;
  avgRating: number;
  reviewCount: number;
  featured: boolean;
  trending: boolean;
  newArrival: boolean;
  bestSeller: boolean;
  festivalSpecial: boolean;
  inStock: boolean;
}

export interface ProductImage {
  id: number;
  imageUrl: string;
  altText?: string;
  displayOrder: number;
  primary: boolean;
  variantId?: number;
}

export interface ProductVariant {
  id: number;
  color: string;
  colorHex?: string;
  size: string;
  sku: string;
  priceOverride?: number;
  effectivePrice: number;
  active: boolean;
  stockQuantity: number;
  availableQuantity: number;
  inStock: boolean;
}

export interface ProductDetail {
  id: number;
  name: string;
  slug: string;
  description?: string;
  shortDescription?: string;
  categoryId: number;
  categoryName: string;
  subcategoryId?: number;
  subcategoryName?: string;
  brandId?: number;
  brandName?: string;
  gender: ProductGender;
  basePrice: number;
  discountPercentage: number;
  discountedPrice: number;
  gstRate: number;
  sku: string;
  barcode?: string;
  material?: string;
  careInstructions?: string;
  featured: boolean;
  trending: boolean;
  newArrival: boolean;
  bestSeller: boolean;
  festivalSpecial: boolean;
  active: boolean;
  avgRating: number;
  reviewCount: number;
  totalSold: number;
  metaTitle?: string;
  metaDescription?: string;
  metaKeywords?: string;
  tags: string[];
  images: ProductImage[];
  variants: ProductVariant[];
}

export interface CategoryRequest {
  name: string;
  description?: string;
  imageUrl?: string;
  icon?: string;
  displayOrder: number;
  active: boolean;
}

export interface SubcategoryRequest {
  categoryId: number;
  name: string;
  description?: string;
  imageUrl?: string;
  displayOrder: number;
  active: boolean;
}

export interface BrandRequest {
  name: string;
  logoUrl?: string;
  description?: string;
  active: boolean;
}

export interface ProductImageRequest {
  imageUrl: string;
  altText?: string;
  displayOrder: number;
  primary: boolean;
  variantId?: number;
}

export interface ProductVariantRequest {
  color: string;
  colorHex?: string;
  size: string;
  sku?: string;
  barcode?: string;
  priceOverride?: number;
  active: boolean;
  initialStock: number;
}

export interface ProductRequest {
  name: string;
  description?: string;
  shortDescription?: string;
  categoryId: number;
  subcategoryId?: number;
  brandId?: number;
  gender: ProductGender;
  basePrice: number;
  discountPercentage: number;
  gstRate: number;
  sku: string;
  barcode?: string;
  material?: string;
  careInstructions?: string;
  featured: boolean;
  trending: boolean;
  newArrival: boolean;
  bestSeller: boolean;
  festivalSpecial: boolean;
  active: boolean;
  metaTitle?: string;
  metaDescription?: string;
  metaKeywords?: string;
  tags?: string[];
  images?: ProductImageRequest[];
  variants?: ProductVariantRequest[];
}

export interface InventoryEntry {
  id: number;
  productVariantId: number;
  productName: string;
  sku: string;
  color: string;
  size: string;
  quantity: number;
  reservedQuantity: number;
  availableQuantity: number;
  reorderLevel: number;
  warehouseLocation?: string;
  lastRestockedAt?: string;
  updatedAt: string;
}

export interface InventoryAdjustRequest {
  quantityChange: number;
  remarks?: string;
  reorderLevel?: number;
  warehouseLocation?: string;
}

export interface ProductSearchParams {
  category?: string;
  subcategory?: string;
  brand?: string;
  gender?: ProductGender;
  minPrice?: number;
  maxPrice?: number;
  color?: string;
  size?: string;
  minRating?: number;
  keyword?: string;
  featured?: boolean;
  trending?: boolean;
  newArrival?: boolean;
  bestSeller?: boolean;
  festivalSpecial?: boolean;
  page?: number;
  pageSize?: number;
  sort?: string;
}
