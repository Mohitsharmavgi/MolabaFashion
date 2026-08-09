import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MAT_DIALOG_DATA, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { ImageUploadComponent } from '../../../shared/components/image-upload/image-upload.component';
import { CategorySummary, SubcategorySummary } from '../../../shared/models';

export interface SubcategoryDialogData {
  subcategory: SubcategorySummary | null;
  categories: CategorySummary[];
  defaultCategoryId: number;
}

@Component({
  selector: 'app-subcategory-form-dialog',
  standalone: true,
  imports: [CommonModule, ReactiveFormsModule, MatDialogModule, MatButtonModule, MatFormFieldModule, MatInputModule, MatSelectModule, MatSlideToggleModule, ImageUploadComponent],
  templateUrl: './subcategory-form-dialog.component.html',
})
export class SubcategoryFormDialogComponent {
  private readonly fb = inject(FormBuilder);
  private readonly dialogRef = inject(MatDialogRef<SubcategoryFormDialogComponent>);
  readonly data = inject<SubcategoryDialogData>(MAT_DIALOG_DATA);

  readonly form = this.fb.group({
    categoryId: [this.data.subcategory?.categoryId ?? this.data.defaultCategoryId, Validators.required],
    name: [this.data.subcategory?.name ?? '', Validators.required],
    description: [this.data.subcategory?.description ?? ''],
    imageUrl: [this.data.subcategory?.imageUrl ?? ''],
    displayOrder: [this.data.subcategory?.displayOrder ?? 0],
    active: [this.data.subcategory?.active ?? true],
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
