import { CommonModule } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormBuilder, FormsModule, ReactiveFormsModule, Validators } from '@angular/forms';
import { MatButtonModule } from '@angular/material/button';
import { MatChipsModule } from '@angular/material/chips';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatIconModule } from '@angular/material/icon';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { MatSlideToggleModule } from '@angular/material/slide-toggle';
import { MatTabsModule } from '@angular/material/tabs';
import { ActivatedRoute, Router } from '@angular/router';
import { ImageUploadComponent } from '../../../shared/components/image-upload/image-upload.component';
import { BrandAdminService } from '../../../core/services/admin/brand-admin.service';
import { CategoryAdminService } from '../../../core/services/admin/category-admin.service';
import { InventoryAdminService } from '../../../core/services/admin/inventory-admin.service';
import { ProductAdminService } from '../../../core/services/admin/product-admin.service';
import { SubcategoryAdminService } from '../../../core/services/admin/subcategory-admin.service';
import { ConfirmDialogService } from '../../../core/services/confirm-dialog.service';
import { ToastService } from '../../../core/services/toast.service';
import {
  BrandSummary, CategorySummary, ProductDetail, ProductGender, ProductImageRequest,
  ProductRequest, ProductVariantRequest, SubcategorySummary,
} from '../../../shared/models';

@Component({
  selector: 'app-product-form',
  standalone: true,
  imports: [
    CommonModule, FormsModule, ReactiveFormsModule,
    MatButtonModule, MatIconModule, MatFormFieldModule, MatInputModule, MatSelectModule,
    MatSlideToggleModule, MatTabsModule, MatChipsModule, ImageUploadComponent,
  ],
  templateUrl: './product-form.component.html',
  styleUrl: './product-form.component.scss',
})
export class ProductFormComponent implements OnInit {
  private readonly fb = inject(FormBuilder);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);
  private readonly productService = inject(ProductAdminService);
  private readonly categoryService = inject(CategoryAdminService);
  private readonly subcategoryService = inject(SubcategoryAdminService);
  private readonly brandService = inject(BrandAdminService);
  private readonly inventoryService = inject(InventoryAdminService);
  private readonly confirmDialog = inject(ConfirmDialogService);
  private readonly toast = inject(ToastService);

  readonly isEditMode = signal(false);
  readonly productId = signal<number | null>(null);
  readonly product = signal<ProductDetail | null>(null);
  readonly categories = signal<CategorySummary[]>([]);
  readonly subcategories = signal<SubcategorySummary[]>([]);
  readonly brands = signal<BrandSummary[]>([]);
  readonly saving = signal(false);
  readonly tags = signal<string[]>([]);

  newImageUrl = '';
  readonly newVariant = this.fb.group({
    color: [''],
    colorHex: [''],
    size: [''],
    priceOverride: [null as number | null],
    initialStock: [0],
  });

  readonly form = this.fb.group({
    name: ['', Validators.required],
    description: [''],
    shortDescription: [''],
    categoryId: [null as number | null, Validators.required],
    subcategoryId: [null as number | null],
    brandId: [null as number | null],
    gender: ['UNISEX' as ProductGender, Validators.required],
    basePrice: [0, [Validators.required, Validators.min(0.01)]],
    discountPercentage: [0],
    gstRate: [5],
    sku: ['', Validators.required],
    barcode: [''],
    material: [''],
    careInstructions: [''],
    featured: [false],
    trending: [false],
    newArrival: [true],
    bestSeller: [false],
    festivalSpecial: [false],
    active: [true],
    metaTitle: [''],
    metaDescription: [''],
    metaKeywords: [''],
  });

  readonly newImages = this.fb.array<ReturnType<FormBuilder['group']>>([]);
  readonly newVariants = this.fb.array<ReturnType<FormBuilder['group']>>([]);

  ngOnInit(): void {
    this.categoryService.listAll().subscribe((categories) => this.categories.set(categories));
    this.brandService.listAll().subscribe((page) => this.brands.set(page.content));

    const slug = this.route.snapshot.paramMap.get('slug');
    if (slug) {
      this.isEditMode.set(true);
      this.loadProduct(slug);
    }

    this.form.get('categoryId')?.valueChanges.subscribe((categoryId) => {
      if (categoryId) {
        this.subcategoryService.listByCategory(categoryId).subscribe((subs) => this.subcategories.set(subs));
      }
    });
  }

  private loadProduct(slug: string): void {
    this.productService.getBySlug(slug).subscribe((product) => {
      this.product.set(product);
      this.productId.set(product.id);
      this.tags.set(product.tags ?? []);
      this.form.patchValue({
        name: product.name,
        description: product.description,
        shortDescription: product.shortDescription,
        categoryId: product.categoryId,
        subcategoryId: product.subcategoryId,
        brandId: product.brandId,
        gender: product.gender,
        basePrice: product.basePrice,
        discountPercentage: product.discountPercentage,
        gstRate: product.gstRate,
        sku: product.sku,
        barcode: product.barcode,
        material: product.material,
        careInstructions: product.careInstructions,
        featured: product.featured,
        trending: product.trending,
        newArrival: product.newArrival,
        bestSeller: product.bestSeller,
        festivalSpecial: product.festivalSpecial,
        active: product.active,
        metaTitle: product.metaTitle,
        metaDescription: product.metaDescription,
        metaKeywords: product.metaKeywords,
      });
      this.subcategoryService.listByCategory(product.categoryId).subscribe((subs) => this.subcategories.set(subs));
    });
  }

  addTag(event: { value: string; chipInput?: { clear: () => void } }): void {
    const value = (event.value || '').trim();
    if (value) {
      this.tags.update((tags) => [...tags, value]);
    }
    event.chipInput?.clear();
  }

  removeTag(tag: string): void {
    this.tags.update((tags) => tags.filter((t) => t !== tag));
  }

  addNewImageRow(): void {
    this.newImages.push(this.fb.group({
      imageUrl: ['', Validators.required],
      altText: [''],
      primary: [this.newImages.length === 0],
    }));
  }

  removeNewImageRow(index: number): void {
    this.newImages.removeAt(index);
  }

  addNewVariantRow(): void {
    this.newVariants.push(this.fb.group({
      color: ['', Validators.required],
      colorHex: [''],
      size: ['', Validators.required],
      priceOverride: [null as number | null],
      initialStock: [0, [Validators.required, Validators.min(0)]],
    }));
  }

  removeNewVariantRow(index: number): void {
    this.newVariants.removeAt(index);
  }

  addImageToExisting(): void {
    const productId = this.productId();
    const url = this.newImageUrl.trim();
    if (!productId || !url) return;

    const request: ProductImageRequest = { imageUrl: url, displayOrder: 0, primary: !this.product()?.images.length };
    this.productService.addImage(productId, request).subscribe(() => {
      this.toast.success('Image added');
      this.newImageUrl = '';
      this.reloadCurrent();
    });
  }

  removeImageFromExisting(imageId: number): void {
    const productId = this.productId();
    if (!productId) return;
    this.productService.removeImage(productId, imageId).subscribe(() => {
      this.toast.info('Image removed');
      this.reloadCurrent();
    });
  }

  addVariantToExisting(): void {
    const productId = this.productId();
    const value = this.newVariant.getRawValue();
    if (!productId || !value.color || !value.size) return;

    const request: ProductVariantRequest = {
      color: value.color,
      colorHex: value.colorHex || undefined,
      size: value.size,
      active: true,
      initialStock: value.initialStock ?? 0,
      priceOverride: value.priceOverride ?? undefined,
    };
    this.productService.addVariant(productId, request).subscribe(() => {
      this.toast.success('Variant added');
      this.newVariant.reset({ color: '', colorHex: '', size: '', priceOverride: null, initialStock: 0 });
      this.reloadCurrent();
    });
  }

  removeVariantFromExisting(variantId: number): void {
    this.confirmDialog.confirm({
      title: 'Remove Variant',
      message: 'Remove this variant? This will fail if it has existing orders.',
      danger: true,
    }).subscribe((confirmed) => {
      if (!confirmed) return;
      this.productService.removeVariant(variantId).subscribe(() => {
        this.toast.info('Variant removed');
        this.reloadCurrent();
      });
    });
  }

  adjustStock(variantId: number, delta: number): void {
    this.inventoryService.adjust(variantId, { quantityChange: delta, remarks: 'Admin manual adjustment' }).subscribe(() => {
      this.toast.success('Stock updated');
      this.reloadCurrent();
    });
  }

  private reloadCurrent(): void {
    const product = this.product();
    if (product) {
      this.loadProduct(product.slug);
    }
  }

  save(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.saving.set(true);
    const value = this.form.getRawValue();

    const request: ProductRequest = {
      name: value.name!,
      description: value.description || undefined,
      shortDescription: value.shortDescription || undefined,
      categoryId: value.categoryId!,
      subcategoryId: value.subcategoryId || undefined,
      brandId: value.brandId || undefined,
      gender: value.gender!,
      basePrice: value.basePrice!,
      discountPercentage: value.discountPercentage ?? 0,
      gstRate: value.gstRate ?? 5,
      sku: value.sku!,
      barcode: value.barcode || undefined,
      material: value.material || undefined,
      careInstructions: value.careInstructions || undefined,
      featured: !!value.featured,
      trending: !!value.trending,
      newArrival: !!value.newArrival,
      bestSeller: !!value.bestSeller,
      festivalSpecial: !!value.festivalSpecial,
      active: !!value.active,
      metaTitle: value.metaTitle || undefined,
      metaDescription: value.metaDescription || undefined,
      metaKeywords: value.metaKeywords || undefined,
      tags: this.tags(),
    };

    if (!this.isEditMode()) {
      request.images = this.newImages.getRawValue() as ProductImageRequest[];
      request.variants = this.newVariants.getRawValue() as ProductVariantRequest[];
    }

    const productId = this.productId();
    const request$ = this.isEditMode() && productId
      ? this.productService.update(productId, request)
      : this.productService.create(request);

    request$.subscribe({
      next: (saved) => {
        this.toast.success(this.isEditMode() ? 'Product updated successfully' : 'Product created successfully');
        this.saving.set(false);
        this.router.navigate(['/admin/products/edit', saved.slug]);
      },
      error: () => this.saving.set(false),
    });
  }

  cancel(): void {
    this.router.navigate(['/admin/products']);
  }
}
