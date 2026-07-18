import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { CmsAdminService, CmsPageAdminRequest } from '../../../core/services/admin/cms-admin.service';
import { CmsPage } from '../../../core/services/cms.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';
import { CmsPageFormDialogComponent } from './cms-page-form-dialog.component';

@Component({
  selector: 'app-cms-pages-list',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatTableModule],
  templateUrl: './cms-pages-list.component.html',
  styleUrl: './cms-pages-list.component.scss',
})
export class CmsPagesListComponent implements OnInit {
  private readonly cmsService = inject(CmsAdminService);
  private readonly dialog = inject(MatDialog);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly pages = signal<CmsPage[]>([]);
  readonly loading = signal(true);
  readonly displayedColumns = ['title', 'slug', 'published', 'actions'];

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.cmsService.listAll().subscribe({
      next: (pages) => {
        this.pages.set(pages);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  openCreate(): void {
    this.dialog.open(CmsPageFormDialogComponent, { width: '640px', data: null }).afterClosed().subscribe((result: CmsPageAdminRequest) => {
      if (!result) return;
      this.cmsService.create(result).subscribe(() => {
        this.toast.success('Page created successfully');
        this.load();
      });
    });
  }

  openEdit(page: CmsPage): void {
    this.dialog.open(CmsPageFormDialogComponent, { width: '640px', data: page }).afterClosed().subscribe((result: CmsPageAdminRequest) => {
      if (!result) return;
      this.cmsService.update(page.id, result).subscribe(() => {
        this.toast.success('Page updated successfully');
        this.load();
      });
    });
  }

  delete(page: CmsPage): void {
    this.confirmDialog.confirm({
      title: 'Delete Page',
      message: `Delete page "${page.title}"?`,
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.cmsService.delete(page.id).subscribe(() => {
        this.toast.info('Page deleted');
        this.load();
      });
    });
  }
}
