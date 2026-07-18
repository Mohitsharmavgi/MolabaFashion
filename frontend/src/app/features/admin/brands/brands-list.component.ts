import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatTableModule } from '@angular/material/table';
import { BrandAdminService } from '../../../core/services/admin/brand-admin.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';
import { BrandRequest, BrandSummary } from '../../../shared/models';
import { BrandFormDialogComponent } from './brand-form-dialog.component';

@Component({
  selector: 'app-brands-list',
  standalone: true,
  imports: [CommonModule, FormsModule, MatButtonModule, MatIconModule, MatTableModule, MatFormFieldModule, MatInputModule],
  templateUrl: './brands-list.component.html',
  styleUrl: './brands-list.component.scss',
})
export class BrandsListComponent implements OnInit {
  private readonly brandService = inject(BrandAdminService);
  private readonly dialog = inject(MatDialog);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly brands = signal<BrandSummary[]>([]);
  readonly loading = signal(true);
  searchTerm = '';
  readonly displayedColumns = ['name', 'slug', 'active', 'actions'];

  ngOnInit(): void {
    this.load();
  }

  private load(search?: string): void {
    this.loading.set(true);
    this.brandService.listAll(search).subscribe({
      next: (page) => {
        this.brands.set(page.content);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  search(term: string): void {
    this.load(term);
  }

  openCreate(): void {
    this.dialog.open(BrandFormDialogComponent, { width: '480px', data: null }).afterClosed().subscribe((result: BrandRequest) => {
      if (!result) return;
      this.brandService.create(result).subscribe(() => {
        this.toast.success('Brand created successfully');
        this.load();
      });
    });
  }

  openEdit(brand: BrandSummary): void {
    this.dialog.open(BrandFormDialogComponent, { width: '480px', data: brand }).afterClosed().subscribe((result: BrandRequest) => {
      if (!result) return;
      this.brandService.update(brand.id, result).subscribe(() => {
        this.toast.success('Brand updated successfully');
        this.load();
      });
    });
  }

  delete(brand: BrandSummary): void {
    this.confirmDialog.confirm({
      title: 'Delete Brand',
      message: `Delete brand "${brand.name}"?`,
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.brandService.delete(brand.id).subscribe(() => {
        this.toast.info('Brand deleted');
        this.load();
      });
    });
  }
}
