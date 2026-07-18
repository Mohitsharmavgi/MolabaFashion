import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { CouponAdminService } from '../../../core/services/admin/coupon-admin.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';
import { AdminCoupon, CouponAdminRequest } from '../../../shared/models';
import { CouponFormDialogComponent } from './coupon-form-dialog.component';

@Component({
  selector: 'app-coupons-list',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatTableModule],
  templateUrl: './coupons-list.component.html',
  styleUrl: './coupons-list.component.scss',
})
export class CouponsListComponent implements OnInit {
  private readonly couponService = inject(CouponAdminService);
  private readonly dialog = inject(MatDialog);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly coupons = signal<AdminCoupon[]>([]);
  readonly loading = signal(true);
  readonly displayedColumns = ['code', 'discount', 'minOrder', 'usage', 'validity', 'active', 'actions'];

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.couponService.search().subscribe({
      next: (page) => {
        this.coupons.set(page.content);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  openCreate(): void {
    this.dialog.open(CouponFormDialogComponent, { width: '480px', data: null }).afterClosed().subscribe((result: CouponAdminRequest) => {
      if (!result) return;
      this.couponService.create(result).subscribe(() => {
        this.toast.success('Coupon created successfully');
        this.load();
      });
    });
  }

  openEdit(coupon: AdminCoupon): void {
    this.dialog.open(CouponFormDialogComponent, { width: '480px', data: coupon }).afterClosed().subscribe((result: CouponAdminRequest) => {
      if (!result) return;
      this.couponService.update(coupon.id, result).subscribe(() => {
        this.toast.success('Coupon updated successfully');
        this.load();
      });
    });
  }

  delete(coupon: AdminCoupon): void {
    this.confirmDialog.confirm({
      title: 'Delete Coupon',
      message: `Delete coupon "${coupon.code}"?`,
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.couponService.delete(coupon.id).subscribe(() => {
        this.toast.info('Coupon deleted');
        this.load();
      });
    });
  }
}
