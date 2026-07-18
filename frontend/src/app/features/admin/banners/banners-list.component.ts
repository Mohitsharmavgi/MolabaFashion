import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { BannerAdminRequest, BannerAdminService } from '../../../core/services/admin/banner-admin.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';
import { Banner } from '../../../shared/models';
import { BannerFormDialogComponent } from './banner-form-dialog.component';

@Component({
  selector: 'app-banners-list',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatTableModule],
  templateUrl: './banners-list.component.html',
  styleUrl: './banners-list.component.scss',
})
export class BannersListComponent implements OnInit {
  private readonly bannerService = inject(BannerAdminService);
  private readonly dialog = inject(MatDialog);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly banners = signal<Banner[]>([]);
  readonly loading = signal(true);
  readonly displayedColumns = ['preview', 'title', 'position', 'displayOrder', 'active', 'actions'];

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.bannerService.listAll().subscribe({
      next: (banners) => {
        this.banners.set(banners);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  openCreate(): void {
    this.dialog.open(BannerFormDialogComponent, { width: '480px', data: null }).afterClosed().subscribe((result: BannerAdminRequest) => {
      if (!result) return;
      this.bannerService.create(result).subscribe(() => {
        this.toast.success('Banner created successfully');
        this.load();
      });
    });
  }

  openEdit(banner: Banner): void {
    this.dialog.open(BannerFormDialogComponent, { width: '480px', data: banner }).afterClosed().subscribe((result: BannerAdminRequest) => {
      if (!result) return;
      this.bannerService.update(banner.id, result).subscribe(() => {
        this.toast.success('Banner updated successfully');
        this.load();
      });
    });
  }

  delete(banner: Banner): void {
    this.confirmDialog.confirm({
      title: 'Delete Banner',
      message: `Delete banner "${banner.title}"?`,
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.bannerService.delete(banner.id).subscribe(() => {
        this.toast.info('Banner deleted');
        this.load();
      });
    });
  }
}
