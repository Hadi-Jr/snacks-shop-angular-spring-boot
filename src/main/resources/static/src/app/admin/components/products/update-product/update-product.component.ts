import {Component, inject, OnInit} from '@angular/core';
import {ActivatedRoute} from "@angular/router";
import {GeneralProductsService} from "../../../../general/services/general-products.service";
import {ProductDetailsService} from "../../../../general/services/product-details.service";
import {FormArray, FormBuilder, FormGroup, Validators} from "@angular/forms";
import {GeneralCategoriesService} from "../../../../general/services/general-categories.service";
import {AdminProductService} from "../../../services/admin-product.service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-update-product',
  templateUrl: './update-product.component.html'
})
export class UpdateProductComponent implements OnInit{

  productId: any;

  activatedRoute = inject(ActivatedRoute);

  productDetailsService = inject(ProductDetailsService);

  productDetails: any;

  productForm!: FormGroup;

  fb = inject(FormBuilder);

  allCategories: any[] = [];

  generalCategoryService = inject(GeneralCategoriesService);

  adminProductService = inject(AdminProductService);

  snackbar = inject(MatSnackBar);

  brands:string[]=[];
  ngOnInit() {
    this.activatedRoute.paramMap.subscribe(params => {
      this.productId = params.get("productId");
      this.getProductDetails(this.productId);
    });


    this.productForm = this.fb.group({
      productName: ['', Validators.required],
      sku: ['', Validators.required],
      price: [0, [Validators.required, Validators.min(0)]],
      promo: [0, Validators.min(0)],
      featured: [false],
      brand: [''],
      quantity: [0, [Validators.required, Validators.min(0)]],
      shortDescription: [''],
      longDescription: [''],
      status: ['AVAILABLE', Validators.required],
      categoryId: ['', Validators.required],
      images: [[]],
      variations: this.fb.array([this.createVariation()])
    });

    this.adminProductService.brands().subscribe({next:b=>this.brands=b,error:()=>this.brands=[]});
    this.loadCategories();
  }

  updateProduct() {
    const productData = {
      id: this.productId,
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

    this.adminProductService.updateProduct(productData).subscribe(() => {

      this.snackbar.open("Product has been updated!", 'Close', {duration: 3000});
      this.getProductDetails(this.productId);
    }, () => this.snackbar.open("Could not save. Check the SKU, pack codes, prices and active carts.", "Close", {duration:4000}));
  }

  getProductDetails(productId: any) {
    this.productDetailsService.getProductDetails(productId).subscribe((res: any) => {

      res.images.forEach((image: any) => {
        const value = image.image;
        image.image = value?.startsWith('aHR0c')
          ? atob(value)
          : 'data:image/jpeg;base64,' + value;
      });

      this.productDetails = res;

      this.productForm.patchValue({
        productName: res.productName,
        sku: res.sku,
        price: res.price,
        promo: res.promo,
        featured: !!res.featured,
        brand: res.brand,
        quantity: res.quantity,
        shortDescription: res.shortDescription,
        longDescription: res.longDescription,
        status: res.status,
        categoryId: res.categoryId,
        images: []
      });

      this.variations.clear();
      res.variations.forEach((v: any) => {
        this.variations.push(
          this.fb.group({
            variationId: [v.variationId],
            optionName: [v.optionName, Validators.required],
            optionValue: [v.optionValue, Validators.required],
            variationCode: [v.variationCode, Validators.required],
            variationPrice: [v.variationPrice, Validators.required]
          })
        );
      });

    });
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

  removeImage(imageId:number){
    if(!confirm('Remove this uploaded image?'))return;
    this.adminProductService.removeImage(this.productId,imageId).subscribe({next:()=>this.getProductDetails(this.productId),
      error:()=>this.snackbar.open('Image could not be removed.','Close')});
  }
}
