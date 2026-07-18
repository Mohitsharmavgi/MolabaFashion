export type BannerPosition = 'HERO_SLIDER' | 'CATEGORY_STRIP' | 'OFFER_SECTION' | 'FESTIVAL_COLLECTION';

export interface Banner {
  id: number;
  title: string;
  subtitle?: string;
  imageUrl: string;
  linkUrl?: string;
  position: BannerPosition;
  displayOrder: number;
  active: boolean;
  startDate?: string;
  endDate?: string;
}
