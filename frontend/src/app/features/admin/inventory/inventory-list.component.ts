import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatPaginatorModule, PageEvent } from '@angular/material/paginator';
import { MatTableModule } from '@angular/material/table';
import { InventoryAdminService } from '../../../core/services/admin/inventory-admin.service';
import { ToastService } from '../../../core/services/toast.service';
import { InventoryEntry } from '../../../shared/models';
import { StockAdjustDialogComponent } from './stock-adjust-dialog.component';

@Component({
  selector: 'app-inventory-list',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatTableModule, MatPaginatorModule],
  templateUrl: './inventory-list.component.html',
  styleUrl: './inventory-list.component.scss',
})
export class InventoryListComponent implements OnInit {
  private readonly inventoryService = inject(InventoryAdminService);
  private readonly dialog = inject(MatDialog);
  private readonly toast = inject(ToastService);

  readonly entries = signal<InventoryEntry[]>([]);
  readonly totalElements = signal(0);
  readonly pageIndex = signal(0);
  readonly pageSize = signal(20);
  readonly loading = signal(true);
  readonly displayedColumns = ['product', 'sku', 'variant', 'quantity', 'available', 'reorderLevel', 'actions'];

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.inventoryService.lowStock(this.pageIndex(), this.pageSize()).subscribe({
      next: (page) => {
        this.entries.set(page.content);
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

  adjust(entry: InventoryEntry): void {
    this.dialog.open(StockAdjustDialogComponent, { width: '420px', data: entry }).afterClosed().subscribe((result) => {
      if (!result) return;
      this.inventoryService.adjust(entry.productVariantId, result).subscribe(() => {
        this.toast.success('Stock adjusted successfully');
        this.load();
      });
    });
  }
}
