import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatTableModule } from '@angular/material/table';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ReviewAdminService } from '../../../core/services/admin/review-admin.service';
import { ToastService } from '../../../core/services/toast.service';
import { RatingStarsComponent } from '../../../shared/components/rating-stars/rating-stars.component';
import { Review } from '../../../shared/models';

@Component({
  selector: 'app-reviews-list',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatTableModule, MatPaginatorModule, RatingStarsComponent],
  templateUrl: './reviews-list.component.html',
  styleUrl: './reviews-list.component.scss',
})
export class ReviewsListComponent implements OnInit {
  private readonly reviewService = inject(ReviewAdminService);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly reviews = signal<Review[]>([]);
  readonly totalElements = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(20);
  readonly loading = signal(true);
  readonly displayedColumns = ['product', 'rating', 'comment', 'status', 'actions'];

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.reviewService.search(this.pageIndex(), this.pageSize()).subscribe({
      next: (page) => {
        this.reviews.set(page.content);
        this.totalElements.set(page.totalElements);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  onPageChange(event: PageEvent): void {
    this.pageIndex.set(event.pageIndex);
    this.pageSize.set(event.pageSize);
    this.load();
  }

  toggleApproval(review: Review): void {
    this.reviewService.setApproved(review.id, !review.approved).subscribe(() => {
      this.toast.success(review.approved ? 'Review hidden' : 'Review approved');
      this.load();
    });
  }

  delete(review: Review): void {
    this.confirmDialog.confirm({
      title: 'Delete Review',
      message: 'Delete this review permanently?',
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.reviewService.delete(review.id).subscribe(() => {
        this.toast.info('Review deleted');
        this.load();
      });
    });
  }
}
