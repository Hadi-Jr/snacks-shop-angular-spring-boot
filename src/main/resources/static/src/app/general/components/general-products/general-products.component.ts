import {catalogPhoto} from '../../catalog-photo';
import { Component, Input, inject, OnInit } from '@angular/core';
import { ActivatedRoute } from '@angular/router';
import { GeneralProductsService } from '../../services/general-products.service';

@Component({
  selector: 'app-general-products',
  templateUrl: './general-products.component.html',
  styleUrls: ['./general-products.component.css']
})
export class GeneralProductsComponent implements OnInit {

  @Input() featuredOnly = false;
  generalProductsService = inject(GeneralProductsService);

  allProducts: any[] = [];
  visibleProducts: any[] = [];

  route = inject(ActivatedRoute);
  search = "";
  category = "";
  categories: string[] = [];
  filteredProducts: any[] = [];
  loadFailed = false;
  isLoading = false;

  readonly pageSize = 8;
  currentPage = 1;

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(params => {
      this.search = params.get("q") || "";
      this.filterProducts();
    });
    this.getAllProducts();
  }

  getAllProducts(): void {
    this.isLoading = true;
    this.loadFailed = false;
    this.allProducts = [];
    this.visibleProducts = [];
    this.currentPage = 1;

    this.generalProductsService.getAllProducts().subscribe((res: any) => {
        res.forEach((product:any) => {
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
          this.allProducts.push(product);
        });

        this.categories = Array.from(new Set<string>(this.allProducts.map(p => p.categoryName).filter(Boolean))).sort();
        this.filterProducts();
        this.isLoading = false;
      }, () => {
        this.loadFailed = true;
        this.isLoading = false;
      }
    );
  }

  filterProducts(): void {
    const term = this.search.trim().toLowerCase();
    this.filteredProducts = this.allProducts.filter(product =>
      (!this.category || product.categoryName === this.category) &&
      [product.productName, product.brand].some(value => value?.toLowerCase().includes(term)));
    this.currentPage = 1;
    this.updateVisibleProducts();
  }

  loadMore(): void {
    this.currentPage++;
    this.updateVisibleProducts();
  }

  private updateVisibleProducts(): void {
    const endIndex = this.currentPage * this.pageSize;
    if (this.featuredOnly) {
      const picks = this.allProducts.filter(p=>p.featured && p.quantity>0 && !p.unavailable);
      this.visibleProducts = (picks.length ? picks : this.allProducts.filter(p=>p.quantity>0 && !p.unavailable)).slice(0,4);
    } else this.visibleProducts = this.filteredProducts.slice(0,endIndex);
  }

  get hasMore(): boolean {
    return this.visibleProducts.length < this.filteredProducts.length;
  }
}
