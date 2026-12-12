import {ActivatedRoute} from '@angular/router';
import {catalogPhoto} from '../../../general/catalog-photo';
import {Component, inject, OnInit} from '@angular/core';
import {AdminProductService} from "../../services/admin-product.service";

@Component({
  selector: 'app-products',
  templateUrl: './products.component.html',
  styleUrls: ['./products.component.css']
})
export class ProductsComponent implements OnInit{
  adminProductService = inject(AdminProductService);

  allProducts: any[] = [];
  isLoading = false;

  route=inject(ActivatedRoute);
  searchedSku=''; brand=''; stock=''; sort='name'; page=1; message='';
  get filtered(){
    return this.allProducts.filter(p=>(!this.brand || p.brand===this.brand) && [p.sku,p.brand,p.productName].join(' ').toLowerCase().includes(this.searchedSku.toLowerCase()) &&
      (!this.stock || (this.stock==='out'?p.quantity===0:p.quantity>0 && p.quantity<=5)))
      .sort((a,b)=>this.sort==='stock'?a.quantity-b.quantity:this.sort==='price'?a.price-b.price:a.productName.localeCompare(b.productName));
  }

  ngOnInit(): void {
    this.route.queryParamMap.subscribe(p=>{this.brand=p.get("brand")||"";this.stock=p.get("stock")||"";this.page=1;});
    this.getAllProducts();
  }

  getAllProducts(): void {
    this.isLoading = true;
    this.allProducts = [];
    this.adminProductService.getAllProducts().subscribe( (res: any) => {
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
        if(!product.mainImage?.image)product.mainImage={image:catalogPhoto(product.productName)};
        this.allProducts.push(product);
      });
      this.isLoading = false;
      },
      () => { this.isLoading = false; this.message="Products could not be loaded."; }
    );
  }

  deleteProduct(productId: any): void {
    if(!confirm("Delete this product?"))return;
    this.adminProductService.deleteProduct(productId).subscribe(() => {
      this.page=1;this.getAllProducts();
    },()=>this.message="Could not delete. Deactivate products with shopping history.");
  }

}
