import { CommonModule } from '@angular/common';
import { Component, HostListener, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatBadgeModule } from '@angular/material/badge';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatMenuModule } from '@angular/material/menu';
import { MatToolbarModule } from '@angular/material/toolbar';
import { Router, RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';
import { CartService } from '../../../core/services/cart.service';
import { CatalogService } from '../../../core/services/catalog.service';
import { WishlistService } from '../../../core/services/wishlist.service';
import { CategorySummary } from '../../models';

@Component({
  selector: 'app-header',
  standalone: true,
  imports: [
    CommonModule, FormsModule, RouterLink, RouterLinkActive,
    MatToolbarModule, MatIconModule, MatButtonModule, MatMenuModule, MatBadgeModule,
  ],
  templateUrl: './header.component.html',
  styleUrl: './header.component.scss',
})
export class HeaderComponent implements OnInit {
  readonly megaMenu = signal<CategorySummary[]>([]);
  readonly isScrolled = signal(false);
  readonly mobileMenuOpen = signal(false);
  searchTerm = '';

  constructor(
    readonly authService: AuthService,
    readonly cartService: CartService,
    readonly wishlistService: WishlistService,
    private readonly catalogService: CatalogService,
    private readonly router: Router,
  ) {}

  ngOnInit(): void {
    this.catalogService.getMegaMenu().subscribe({ next: (categories) => this.megaMenu.set(categories) });

    if (this.authService.isAuthenticated()) {
      this.cartService.refresh().subscribe();
      this.wishlistService.refresh().subscribe();
    }
  }

  @HostListener('window:scroll')
  onScroll(): void {
    this.isScrolled.set(window.scrollY > 12);
  }

  submitSearch(): void {
    const term = this.searchTerm.trim();
    if (term) {
      this.router.navigate(['/shop'], { queryParams: { keyword: term } });
      this.mobileMenuOpen.set(false);
    }
  }

  toggleMobileMenu(): void {
    this.mobileMenuOpen.update((open) => !open);
  }

  logout(): void {
    this.authService.logout().subscribe();
    this.cartService.clearLocal();
    this.wishlistService.clearLocal();
    this.router.navigate(['/']);
  }
}
