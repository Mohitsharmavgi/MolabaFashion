import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import { CategoryAdminService } from '../../../core/services/admin/category-admin.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';
import { CategoryRequest, CategorySummary } from '../../../shared/models';
import { CategoryFormDialogComponent } from './category-form-dialog.component';

@Component({
  selector: 'app-categories-list',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatTableModule],
  templateUrl: './categories-list.component.html',
  styleUrl: './categories-list.component.scss',
})
export class CategoriesListComponent implements OnInit {
  private readonly categoryService = inject(CategoryAdminService);
  private readonly dialog = inject(MatDialog);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly categories = signal<CategorySummary[]>([]);
  readonly loading = signal(true);
  readonly displayedColumns = ['name', 'slug', 'displayOrder', 'active', 'actions'];

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.categoryService.listAll().subscribe({
      next: (categories) => {
        this.categories.set(categories);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  openCreate(): void {
    this.dialog.open(CategoryFormDialogComponent, { width: '480px', data: null }).afterClosed().subscribe((result: CategoryRequest) => {
      if (!result) return;
      this.categoryService.create(result).subscribe(() => {
        this.toast.success('Category created successfully');
        this.load();
      });
    });
  }

  openEdit(category: CategorySummary): void {
    this.dialog.open(CategoryFormDialogComponent, { width: '480px', data: category }).afterClosed().subscribe((result: CategoryRequest) => {
      if (!result) return;
      this.categoryService.update(category.id, result).subscribe(() => {
        this.toast.success('Category updated successfully');
        this.load();
      });
    });
  }

  delete(category: CategorySummary): void {
    this.confirmDialog.confirm({
      title: 'Delete Category',
      message: `Delete category "${category.name}"? This cannot be undone.`,
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.categoryService.delete(category.id).subscribe(() => {
        this.toast.info('Category deleted');
        this.load();
      });
    });
  }
}
