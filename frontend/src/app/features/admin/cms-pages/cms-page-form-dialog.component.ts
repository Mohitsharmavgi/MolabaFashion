import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { CmsPage } from '../../../core/services/cms.service';

@Component({
  selector: 'app-cms-page-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSlideToggleModule],
  templateUrl: './cms-page-form-dialog.component.html',
})
export class CmsPageFormDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<CmsPageFormDialogComponent>);
  readonly data = inject<CmsPage | null>(MAT_DIALOG_DATA);

  readonly form = this.fb.group({
    slug: [this.data?.slug ?? '', Validators.required],
    title: [this.data?.title ?? '', Validators.required],
    content: [this.data?.content ?? '', Validators.required],
    metaTitle: [this.data?.metaTitle ?? ''],
    metaDescription: [this.data?.metaDescription ?? ''],
    published: [this.data?.published ?? true],
  });

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.dialogRef.close(this.form.getRawValue());
  }

  cancel(): void {
    this.dialogRef.close();
  }
}
