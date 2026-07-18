import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatSelectModule } from '@angular/material/select';
import { MatSidenavModule } from '@angular/material/sidenav';
import { MatSliderModule } from '@angular/material/slider';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { combineLatest } from 'rxjs';
import { AuthService } from '../../core/services/auth.service';
import { CatalogService } from '../../core/services/catalog.service';
import { WishlistService } from '../../core/services/wishlist.service';
import { BreadcrumbComponent } from '../../shared/components/breadcrumb/breadcrumb.component';
import { EmptyStateComponent } from '../../shared/components/empty-state/empty-state.component';
import { ProductCardComponent } from '../../shared/components/product-card/product-card.component';
import { BrandSummary, ProductGender, ProductSearchParams, ProductSummary, SubcategorySummary } from '../../shared/models';

export const COLOR_OPTIONS = [
  'Saffron', 'Ivory', 'Rani Pink', 'Mint Green', 'Indigo', 'Charcoal Grey',
  'Royal Blue', 'Maroon', 'Beige', 'Sunshine Yellow', 'Powder Blue', 'Coral',
];
export const SIZE_OPTIONS = ['XS', 'S', 'M', 'L', 'XL', 'XXL', 'Free Size'];

interface ShopRouteData {
  title?: string;
  filters?: Partial<ProductSearchParams>;
}

@Component({
  selector: 'app-shop',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterLink,
    MatSidenavModule, MatFormFieldModule, MatSelectModule, MatSliderModule,
    MatButtonModule, MatIconModule, MatChipsModule, MatPaginatorModule,
    ProductCardComponent, EmptyStateComponent, BreadcrumbComponent,
  ],
  templateUrl: './shop.component.html',
  styleUrl: './shop.component.scss',
})
export class ShopComponent implements OnInit {
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly catalogService = inject(CatalogService);
  readonly authService = inject(AuthService);
  readonly wishlistService = inject(WishlistService);

  readonly colorOptions = COLOR_OPTIONS;
  readonly sizeOptions = SIZE_OPTIONS;

  readonly pageTitle = signal('Shop');
  readonly products = signal<ProductSummary[]>([]);
  readonly totalElements = signal(0);
  readonly pageSize = signal(24);
  readonly pageIndex = signal(0);
  readonly loading = signal(true);
  readonly brands = signal<BrandSummary[]>([]);
  readonly subcategories = signal<SubcategorySummary[]>([]);
  readonly filtersOpen = signal(false);

  keyword = '';
  selectedSubcategory = '';
  selectedBrand = '';
  selectedGender: ProductGender | '' = '';
  selectedColor = '';
  selectedSize = '';
  minPrice: number | null = null;
  maxPrice: number | null = null;
  minRating: number | null = null;
  sort = 'createdAt,desc';

  private categorySlug?: string;
  private fixedFilters: Partial<ProductSearchParams> = {};

  ngOnInit(): void {
    combineLatest([this.route.paramMap, this.route.queryParamMap, this.route.data]).subscribe(([params, query, data]) => {
      this.categorySlug = params.get('categorySlug') ?? undefined;
      const routeData = data as ShopRouteData;
      this.fixedFilters = routeData.filters ?? {};
      this.pageTitle.set(routeData.title ?? (this.categorySlug ? this.titleCase(this.categorySlug) : 'Shop'));
      this.keyword = query.get('keyword') ?? '';
      this.sort = this.fixedFilters.sort ?? 'createdAt,desc';
      this.pageIndex.set(0);

      if (this.categorySlug) {
        this.catalogService.getCategoryBySlug(this.categorySlug).subscribe((category) => {
          this.subcategories.set(category.subcategories ?? []);
        });
      } else {
        this.subcategories.set([]);
      }

      this.search();
    });

    this.catalogService.getBrands().subscribe((page) => this.brands.set(page.content));

    if (this.authService.isAuthenticated()) {
      this.wishlistService.refresh().subscribe();
    }
  }

  search(): void {
    this.loading.set(true);
    const criteria: ProductSearchParams = {
      ...this.fixedFilters,
      category: this.categorySlug,
      subcategory: this.selectedSubcategory || undefined,
      brand: this.selectedBrand || undefined,
      gender: this.selectedGender || undefined,
      color: this.selectedColor || undefined,
      size: this.selectedSize || undefined,
      minPrice: this.minPrice ?? undefined,
      maxPrice: this.maxPrice ?? undefined,
      minRating: this.minRating ?? undefined,
      keyword: this.keyword || undefined,
      page: this.pageIndex(),
      pageSize: this.pageSize(),
      sort: this.sort,
    };

    this.catalogService.searchProducts(criteria).subscribe({
      next: (page) => {
        this.products.set(page.content);
        this.totalElements.set(page.totalElements);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.search();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  applyFilters(): void {
    this.pageIndex.set(0);
    this.search();
    this.filtersOpen.set(false);
  }

  clearFilters(): void {
    this.selectedSubcategory = '';
    this.selectedBrand = '';
    this.selectedGender = '';
    this.selectedColor = '';
    this.selectedSize = '';
    this.minPrice = null;
    this.maxPrice = null;
    this.minRating = null;
    this.applyFilters();
  }

  onWishlistToggle(product: ProductSummary): void {
    if (!this.authService.isAuthenticated()) {
      this.router.navigate(['/auth/login']);
      return;
    }
    this.wishlistService.toggle(product.id).subscribe();
  }

  isWishlisted(productId: number): boolean {
    return this.wishlistService.isWishlisted(productId);
  }

  private titleCase(slug: string): string {
    return slug.split('-').map((w) => w.charAt(0).toUpperCase() + w.slice(1)).join(' ');
  }
}
