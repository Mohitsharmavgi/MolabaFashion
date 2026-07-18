import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatIconModule } from '@angular/material/icon';
import { Router, RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { BannerService } from '../../core/services/banner.service';
import { CatalogService } from '../../core/services/catalog.service';
import { ReviewService } from '../../core/services/review.service';
import { WishlistService } from '../../core/services/wishlist.service';
import { ProductCardComponent } from '../../shared/components/product-card/product-card.component';
import { RatingStarsComponent } from '../../shared/components/rating-stars/rating-stars.component';
import { HeroSliderComponent } from '../../shared/components/hero-slider/hero-slider.component';
import { Banner, CategorySummary, ProductSummary, Review } from '../../shared/models';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [CommonModule, RouterLink, MatIconModule, ProductCardComponent, RatingStarsComponent, HeroSliderComponent],
  templateUrl: './home.component.html',
  styleUrl: './home.component.scss',
})
export class HomeComponent implements OnInit {
  private readonly bannerService = inject(BannerService);
  private readonly catalogService = inject(CatalogService);
  private readonly reviewService = inject(ReviewService);
  private readonly router = inject(Router);
  readonly authService = inject(AuthService);
  readonly wishlistService = inject(WishlistService);

  readonly heroBanners = signal<Banner[]>([]);
  readonly festivalBanners = signal<Banner[]>([]);
  readonly categories = signal<CategorySummary[]>([]);
  readonly trending = signal<ProductSummary[]>([]);
  readonly newArrivals = signal<ProductSummary[]>([]);
  readonly bestSellers = signal<ProductSummary[]>([]);
  readonly featured = signal<ProductSummary[]>([]);
  readonly festivalProducts = signal<ProductSummary[]>([]);
  readonly offerProducts = signal<ProductSummary[]>([]);
  readonly reviews = signal<Review[]>([]);
  readonly galleryImages = signal<string[]>([]);
  readonly loaded = signal(false);

  ngOnInit(): void {
    forkJoin({
      heroBanners: this.bannerService.listByPosition('HERO_SLIDER'),
      festivalBanners: this.bannerService.listByPosition('FESTIVAL_COLLECTION'),
      categories: this.catalogService.getMegaMenu(),
      trending: this.catalogService.searchProducts({ trending: true, pageSize: 8 }),
      newArrivals: this.catalogService.searchProducts({ newArrival: true, pageSize: 8 }),
      bestSellers: this.catalogService.searchProducts({ bestSeller: true, pageSize: 8 }),
      featured: this.catalogService.searchProducts({ featured: true, pageSize: 8 }),
      festivalProducts: this.catalogService.searchProducts({ festivalSpecial: true, pageSize: 8 }),
      offerProducts: this.catalogService.searchProducts({ pageSize: 8, sort: 'discountPercentage,desc' }),
    }).subscribe(({ heroBanners, festivalBanners, categories, trending, newArrivals, bestSellers, featured, festivalProducts, offerProducts }) => {
      this.heroBanners.set(heroBanners);
      this.festivalBanners.set(festivalBanners);
      this.categories.set(categories);
      this.trending.set(trending.content);
      this.newArrivals.set(newArrivals.content);
      this.bestSellers.set(bestSellers.content);
      this.featured.set(featured.content);
      this.festivalProducts.set(festivalProducts.content);
      this.offerProducts.set(offerProducts.content);

      this.galleryImages.set(
        [...featured.content, ...trending.content]
          .map((p) => p.primaryImageUrl)
          .filter((url): url is string => !!url)
          .slice(0, 8),
      );

      this.loadReviewsFor(bestSellers.content.slice(0, 3));
      this.loaded.set(true);
    });

    if (this.authService.isAuthenticated()) {
      this.wishlistService.refresh().subscribe();
    }
  }

  onWishlistToggle(product: ProductSummary): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/auth/login'], { queryParams: { returnUrl: '/' } });
      return;
    }
    this.wishlistService.toggle(product.id).subscribe();
  }

  isWishlisted(productId: number): boolean {
    return this.wishlistService.isWishlisted(productId);
  }

  private loadReviewsFor(products: ProductSummary[]): void {
    if (!products.length) {
      return;
    }
    forkJoin(products.map((p) => this.reviewService.listForProduct(p.id, 0, 1))).subscribe((pages) => {
      this.reviews.set(pages.flatMap((page) => page.content).filter((r) => !!r.comment));
    });
  }
}
