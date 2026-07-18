import { CommonModule } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTabsModule } from '@angular/material/tabs';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';
import { CartService } from '../../core/services/cart.service';
import { CatalogService } from '../../core/services/catalog.service';
import { ReviewService } from '../../core/services/review.service';
import { ToastService } from '../../core/services/toast.service';
import { WishlistService } from '../../core/services/wishlist.service';
import { BreadcrumbComponent } from '../../shared/components/breadcrumb/breadcrumb.component';
import { ProductCardComponent } from '../../shared/components/product-card/product-card.component';
import { QuantitySelectorComponent } from '../../shared/components/quantity-selector/quantity-selector.component';
import { RatingStarsComponent } from '../../shared/components/rating-stars/rating-stars.component';
import { ProductDetail, ProductSummary, ProductVariant, Review } from '../../shared/models';

@Component({
  selector: 'app-product-detail',
  standalone: true,
  imports: [
    CommonModule, ReactiveFormsModule, RouterLink,
    MatButtonModule, MatIconModule, MatTabsModule, MatFormFieldModule, MatInputModule,
    BreadcrumbComponent, RatingStarsComponent, QuantitySelectorComponent, ProductCardComponent,
  ],
  templateUrl: './product-detail.component.html',
  styleUrl: './product-detail.component.scss',
})
export class ProductDetailComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly catalogService = inject(CatalogService);
  private readonly cartService = inject(CartService);
  private readonly reviewService = inject(ReviewService);
  private readonly toast = inject(ToastService);
  private readonly fb = inject(FormBuilder);
  readonly authService = inject(AuthService);
  readonly wishlistService = inject(WishlistService);

  readonly product = signal<ProductDetail | null>(null);
  readonly activeImage = signal<string | null>(null);
  readonly selectedColor = signal<string | null>(null);
  readonly selectedSize = signal<string | null>(null);
  readonly quantity = signal(1);
  readonly relatedProducts = signal<ProductSummary[]>([]);
  readonly reviews = signal<Review[]>([]);
  readonly reviewsTotal = signal(0);
  readonly addingToCart = signal(false);
  readonly loading = signal(true);

  readonly availableColors = computed(() => {
    const variants = this.product()?.variants ?? [];
    return [...new Set(variants.map((v) => v.color))];
  });

  readonly availableSizesForColor = computed(() => {
    const variants = this.product()?.variants ?? [];
    const color = this.selectedColor();
    return variants.filter((v) => v.color === color);
  });

  readonly selectedVariant = computed<ProductVariant | undefined>(() => {
    const variants = this.product()?.variants ?? [];
    return variants.find((v) => v.color === this.selectedColor() && v.size === this.selectedSize());
  });

  readonly reviewForm = this.fb.group({
    rating: [5, [Validators.required, Validators.min(1), Validators.max(5)]],
    title: ['', [Validators.maxLength(150)]],
    comment: ['', [Validators.maxLength(2000)]],
  });

  ngOnInit(): void {
    this.route.paramMap.subscribe((params) => {
      const slug = params.get('slug');
      if (slug) {
        this.loadProduct(slug);
      }
    });

    if (this.authService.isAuthenticated()) {
      this.wishlistService.refresh().subscribe();
    }
  }

  private loadProduct(slug: string): void {
    this.loading.set(true);
    this.catalogService.getProductBySlug(slug).subscribe((product) => {
      this.product.set(product);
      this.activeImage.set(product.images.find((i) => i.primary)?.imageUrl ?? product.images[0]?.imageUrl ?? null);
      this.selectedColor.set(this.availableColors()[0] ?? null);
      const firstAvailable = product.variants.find((v) => v.color === this.selectedColor());
      this.selectedSize.set(firstAvailable?.size ?? null);
      this.quantity.set(1);
      this.loading.set(false);

      this.loadReviews(product.id);
      this.loadRelated(product.categoryName ? product.categoryId : undefined, product.id);
    });
  }

  private loadReviews(productId: number): void {
    this.reviewService.listForProduct(productId, 0, 10).subscribe((page) => {
      this.reviews.set(page.content);
      this.reviewsTotal.set(page.totalElements);
    });
  }

  private loadRelated(categoryId: number | undefined, excludeProductId: number): void {
    if (!categoryId) return;
    this.catalogService.searchProducts({ pageSize: 5 }).subscribe((page) => {
      this.relatedProducts.set(page.content.filter((p) => p.id !== excludeProductId).slice(0, 4));
    });
  }

  selectColor(color: string): void {
    this.selectedColor.set(color);
    const firstSizeForColor = this.product()?.variants.find((v) => v.color === color)?.size ?? null;
    this.selectedSize.set(firstSizeForColor);
    const variantImage = this.product()?.images.find((i) => i.variantId && this.selectedVariant()?.id === i.variantId);
    if (variantImage) {
      this.activeImage.set(variantImage.imageUrl);
    }
  }

  selectSize(size: string): void {
    this.selectedSize.set(size);
  }

  addToCart(): void {
    const variant = this.selectedVariant();
    if (!variant) {
      this.toast.error('Please select a color and size');
      return;
    }
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/auth/login'], { queryParams: { returnUrl: this.router.url } });
      return;
    }

    this.addingToCart.set(true);
    this.cartService.addItem(variant.id, this.quantity()).subscribe({
      next: () => {
        this.toast.success('Added to cart');
        this.addingToCart.set(false);
      },
      error: () => this.addingToCart.set(false),
    });
  }

  toggleWishlistFor(product: ProductSummary): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/auth/login']);
      return;
    }
    this.wishlistService.toggle(product.id).subscribe();
  }

  toggleWishlist(): void {
    const product = this.product();
    if (!product) return;
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/auth/login']);
      return;
    }
    this.wishlistService.toggle(product.id).subscribe();
  }

  submitReview(): void {
    const product = this.product();
    if (!product || this.reviewForm.invalid) {
      this.reviewForm.markAllAsTouched();
      return;
    }
    const value = this.reviewForm.getRawValue();
    this.reviewService.create({
      productId: product.id,
      rating: value.rating!,
      title: value.title || undefined,
      comment: value.comment || undefined,
    }).subscribe({
      next: () => {
        this.toast.success('Thank you for your review!');
        this.reviewForm.reset({ rating: 5, title: '', comment: '' });
        this.loadReviews(product.id);
      },
    });
  }

  toggleReviewLike(review: Review): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/auth/login']);
      return;
    }
    this.reviewService.toggleLike(review.id).subscribe((updated) => {
      this.reviews.update((list) => list.map((r) => (r.id === updated.id ? updated : r)));
    });
  }
}
