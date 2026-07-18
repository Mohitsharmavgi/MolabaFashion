export interface Review {
  id: number;
  productId: number;
  reviewerName: string;
  rating: number;
  title?: string;
  comment?: string;
  verifiedPurchase: boolean;
  likeCount: number;
  likedByCurrentUser: boolean;
  approved: boolean;
  imageUrls: string[];
  createdAt: string;
}

export interface ReviewCreateRequest {
  productId: number;
  rating: number;
  title?: string;
  comment?: string;
  imageUrls?: string[];
}
