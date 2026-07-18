import { CommonModule } from '@angular/common';
import { Component, OnInit, inject } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { RouterLink } from '@angular/router';
import { ToastService } from '../../../core/services/toast.service';
import { WishlistService } from '../../../core/services/wishlist.service';
import { EmptyStateComponent } from '../../../shared/components/empty-state/empty-state.component';

@Component({
  selector: 'app-wishlist-page',
  standalone: true,
  imports: [CommonModule, RouterLink, MatButtonModule, MatIconModule, EmptyStateComponent],
  templateUrl: './wishlist.component.html',
  styleUrl: './wishlist.component.scss',
})
export class WishlistPageComponent implements OnInit {
  readonly wishlistService = inject(WishlistService);
  private readonly toast = inject(ToastService);

  ngOnInit(): void {
    this.wishlistService.refresh().subscribe();
  }

  remove(productId: number): void {
    this.wishlistService.remove(productId).subscribe(() => this.toast.info('Removed from wishlist'));
  }
}
