import {catalogPhoto} from '../../catalog-photo';
import {Component, inject, Input, OnChanges, OnInit, SimpleChanges} from '@angular/core';
import {CategoryProductsService} from "../../services/category-products.service";
import {ActivatedRoute} from "@angular/router";

@Component({
  selector: 'app-category-products',
  templateUrl: './category-products.component.html',
  styleUrls: ['./category-products.component.css']
})
export class CategoryProductsComponent implements OnChanges{

  categoryProductsService = inject(CategoryProductsService);

  loading = false;
  failed = false;
  @Input() categoryId: number | null = null;

  categoryProducts: any[] = [];

  ngOnChanges(changes: SimpleChanges) {
    if (changes['categoryId'] && this.categoryId) {
      this.getCategoryProducts(this.categoryId);
    }
  }

  getCategoryProducts(categoryId: number) {
    this.loading = true;
    this.failed = false;
    this.categoryProducts = [];
    this.categoryProductsService.getCategoryProducts(categoryId).subscribe((res: any) => {

      if (this.categoryId !== categoryId) return;
      this.loading = false;
      this.categoryProducts = res.map((product: any) => {
        if (product.mainImage?.image) {
          const value = product.mainImage.image;


          if (value.startsWith('aHR0c')) {
            product.mainImage.image = atob(product.mainImage.image);
          } else {
            product.mainImage.image =
              'data:image/jpeg;base64,' + value;
          }
        }
        if (!product.mainImage?.image) product.mainImage = {image: catalogPhoto(product.productName)};
        return product;
      });


    }, () => { if (this.categoryId === categoryId) { this.loading = false; this.failed = true; } });
  }
}
