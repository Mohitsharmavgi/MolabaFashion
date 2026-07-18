import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatSelectModule } from '@angular/material/select';
import { MatTableModule } from '@angular/material/table';
import { CategoryAdminService } from '../../../core/services/admin/category-admin.service';
import { SubcategoryAdminService } from '../../../core/services/admin/subcategory-admin.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';
import { CategorySummary, SubcategoryRequest, SubcategorySummary } from '../../../shared/models';
import { SubcategoryFormDialogComponent } from './subcategory-form-dialog.component';

@Component({
  selector: 'app-subcategories-list',
  standalone: true,
  imports: [CommonModule, FormsModule, MatButtonModule, MatIconModule, MatTableModule, MatFormFieldModule, MatSelectModule],
  templateUrl: './subcategories-list.component.html',
  styleUrl: './subcategories-list.component.scss',
})
export class SubcategoriesListComponent implements OnInit {
  private readonly categoryService = inject(CategoryAdminService);
  private readonly subcategoryService = inject(SubcategoryAdminService);
  private readonly dialog = inject(MatDialog);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly categories = signal<CategorySummary[]>([]);
  readonly subcategories = signal<SubcategorySummary[]>([]);
  readonly selectedCategoryId = signal<number | null>(null);
  readonly loading = signal(true);
  readonly displayedColumns = ['name', 'slug', 'displayOrder', 'active', 'actions'];

  ngOnInit(): void {
    this.categoryService.listAll().subscribe((categories) => {
      this.categories.set(categories);
      if (categories.length) {
        this.selectedCategoryId.set(categories[0].id);
        this.loadSubcategories();
      } else {
        this.loading.set(false);
      }
    });
  }

  onCategoryChange(): void {
    this.loadSubcategories();
  }

  private loadSubcategories(): void {
    const categoryId = this.selectedCategoryId();
    if (!categoryId) return;
    this.loading.set(true);
    this.subcategoryService.listByCategory(categoryId).subscribe({
      next: (subcategories) => {
        this.subcategories.set(subcategories);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  openCreate(): void {
    const categoryId = this.selectedCategoryId();
    if (!categoryId) return;
    this.dialog.open(SubcategoryFormDialogComponent, {
      width: '480px',
      data: { subcategory: null, categories: this.categories(), defaultCategoryId: categoryId },
    }).afterClosed().subscribe((result: SubcategoryRequest) => {
      if (!result) return;
      this.subcategoryService.create(result).subscribe(() => {
        this.toast.success('Subcategory created successfully');
        this.loadSubcategories();
      });
    });
  }

  openEdit(subcategory: SubcategorySummary): void {
    this.dialog.open(SubcategoryFormDialogComponent, {
      width: '480px',
      data: { subcategory, categories: this.categories(), defaultCategoryId: subcategory.categoryId },
    }).afterClosed().subscribe((result: SubcategoryRequest) => {
      if (!result) return;
      this.subcategoryService.update(subcategory.id, result).subscribe(() => {
        this.toast.success('Subcategory updated successfully');
        this.loadSubcategories();
      });
    });
  }

  delete(subcategory: SubcategorySummary): void {
    this.confirmDialog.confirm({
      title: 'Delete Subcategory',
      message: `Delete subcategory "${subcategory.name}"?`,
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.subcategoryService.delete(subcategory.id).subscribe(() => {
        this.toast.info('Subcategory deleted');
        this.loadSubcategories();
      });
    });
  }
}
