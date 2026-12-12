import { Component, inject, OnInit } from '@angular/core';
import { FormArray, FormBuilder, FormGroup, Validators } from "@angular/forms";
import { GeneralCategoriesService } from "../../../../general/services/general-categories.service";
import {AdminProductService} from "../../../services/admin-product.service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-add-product',
  templateUrl: './add-product.component.html'
})
export class AddProductComponent implements OnInit {

  productForm!: FormGroup;

  fb = inject(FormBuilder);

  adminProductService = inject(AdminProductService);

  generalCategoryService = inject(GeneralCategoriesService);

  allCategories: any[] = [];

  snackbar = inject(MatSnackBar);

  brands:string[]=[];
  ngOnInit() {
    this.productForm = this.fb.group({
      productName: ['', Validators.required],
      sku: ['', Validators.required],
      price: [0,[Validators.min(0),Validators.required]],
      promo: [0, Validators.min(0)],
      featured: [false],
      brand: ['', Validators.required],
      quantity: [0,[Validators.min(0),Validators.required]],
      shortDescription: ['', Validators.required],
      longDescription: ['', Validators.required],
      status: ['AVAILABLE', Validators.required],
      categoryId: ['', Validators.required],
      images: [[]],
      variations: this.fb.array([])
    });

    this.adminProductService.brands().subscribe({next:b=>this.brands=b,error:()=>this.brands=[]});
    this.loadCategories();
  }

  addProduct() {
    if(this.productForm.invalid){this.productForm.markAllAsTouched();return;}
    const productData = {
      productName: this.productForm.value.productName,
      sku: this.productForm.value.sku,
      price: this.productForm.value.price,
      promo: this.productForm.value.promo,
      featured: this.productForm.value.featured,
      brand: this.productForm.value.brand,
      quantity: this.productForm.value.quantity,
      shortDescription: this.productForm.value.shortDescription,
      longDescription: this.productForm.value.longDescription,
      status: this.productForm.value.status,
      categoryId: this.productForm.value.categoryId,
      images: this.productForm.value.images,
      variations: (this.productForm.get('variations') as FormArray).value
    }

    this.adminProductService.addProduct(productData).subscribe(() => {

      this.snackbar.open("Product has been added!", 'Close', {duration: 3000});
    },()=>this.snackbar.open('Could not save. Check the SKU, stock and pack codes.', 'Close'));
  }

  onImagesSelected(event: any) {
    const files: FileList = event.target.files;
    const imageArray: any[] = [];

    Array.from(files).forEach((file: File) => {
      const reader = new FileReader();
      reader.onload = () => {
        imageArray.push({ image: reader.result?.toString().split(',')[1] });
        this.productForm.patchValue({ images: imageArray });
      };
      reader.readAsDataURL(file);
    });
  }

  loadCategories() {
    this.allCategories = [];
    this.generalCategoryService.getMainCategories().subscribe((res: any) => {
      this.allCategories.push(...res);
    });
    this.generalCategoryService.getSubCategories().subscribe((res: any) => {
      this.allCategories.push(...res);
    });
  }

  createVariation(): FormGroup {
    return this.fb.group({
      optionName: ['', Validators.required],
      optionValue: ['', Validators.required],
      variationCode: ['', Validators.required],
      variationPrice: ['', Validators.required]
    });
  }

  get variations(): FormArray {
    return this.productForm.get('variations') as FormArray;
  }

  addVariation(): void {
    this.variations.push(this.createVariation());
  }

  removeVariation(index: number): void {
    this.variations.removeAt(index);
  }
}
