import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { MatButtonModule } from '@angular/material/button';
import { MatDialog } from '@angular/material/dialog';
import { MatIconModule } from '@angular/material/icon';
import { MatTableModule } from '@angular/material/table';
import {
  EmailTemplate, EmailTemplateAdminService, EmailTemplateRequest,
} from '../../../core/services/admin/email-template-admin.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';
import { EmailTemplateFormDialogComponent } from './email-template-form-dialog.component';

@Component({
  selector: 'app-email-templates-list',
  standalone: true,
  imports: [CommonModule, MatButtonModule, MatIconModule, MatTableModule],
  templateUrl: './email-templates-list.component.html',
  styleUrl: './email-templates-list.component.scss',
})
export class EmailTemplatesListComponent implements OnInit {
  private readonly templateService = inject(EmailTemplateAdminService);
  private readonly dialog = inject(MatDialog);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly templates = signal<EmailTemplate[]>([]);
  readonly loading = signal(true);
  readonly displayedColumns = ['code', 'subject', 'active', 'actions'];

  ngOnInit(): void {
    this.load();
  }

  private load(): void {
    this.loading.set(true);
    this.templateService.listAll().subscribe({
      next: (templates) => {
        this.templates.set(templates);
        this.loading.set(false);
      },
      error: () => this.loading.set(false),
    });
  }

  openCreate(): void {
    this.dialog.open(EmailTemplateFormDialogComponent, { width: '640px', data: null }).afterClosed().subscribe((result: EmailTemplateRequest) => {
      if (!result) return;
      this.templateService.create(result).subscribe(() => {
        this.toast.success('Template created successfully');
        this.load();
      });
    });
  }

  openEdit(template: EmailTemplate): void {
    this.dialog.open(EmailTemplateFormDialogComponent, { width: '640px', data: template }).afterClosed().subscribe((result: EmailTemplateRequest) => {
      if (!result) return;
      this.templateService.update(template.id, result).subscribe(() => {
        this.toast.success('Template updated successfully');
        this.load();
      });
    });
  }

  delete(template: EmailTemplate): void {
    this.confirmDialog.confirm({
      title: 'Delete Email Template',
      message: `Delete template "${template.code}"?`,
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.templateService.delete(template.id).subscribe(() => {
        this.toast.info('Template deleted');
        this.load();
      });
    });
  }
}
