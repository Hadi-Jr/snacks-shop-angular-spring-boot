import {CartBadgeService} from '../../services/cart-badge.service';
import {catalogPhoto} from '../../catalog-photo';
import {Component, inject, OnInit} from '@angular/core';
import {ProductDetailsService} from "../../services/product-details.service";
import {ActivatedRoute} from "@angular/router";
import {UserStorageService} from "../../../storage/user-storage.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {CustomerCartService} from "../../../customer/services/customer-cart.service";
import {GuestCartService} from "../../../guest/services/guest-cart.service";
import {CustomerFavoritesService} from "../../../customer/services/customer-favorites.service";

@Component({
  selector: 'app-product-details',
  templateUrl: './product-details.component.html',
  styleUrls: ['./product-details.component.css']
})
export class ProductDetailsComponent implements OnInit{

  productDetailsService = inject(ProductDetailsService);

  productDetails :any;

  productId :any;

  activatedRoute = inject(ActivatedRoute);

  mainImage :any;

  selectedVariation: any;

  badge = inject(CartBadgeService);
  quantity: number = 1;

  snackbar = inject(MatSnackBar);

  customerCartService = inject(CustomerCartService);

  guestCartService = inject(GuestCartService);

  customerFavoritesService = inject(CustomerFavoritesService);

  ngOnInit() {
    this.activatedRoute.paramMap.subscribe(params => {
      this.productId = params.get("productId");
      this.getProductDetails(this.productId);
    });
  }

  getProductDetails(productId: any) {
    this.productDetailsService.getProductDetails(productId).subscribe((res: any) => {

      res.images ??= [];
      res.images.forEach((image: any) => {
        const value = image.image;
        if (value?.startsWith('aHR0c')) {
          image.image = atob(value);
        }

        else {
          image.image = 'data:image/jpeg;base64,' + value;
        }
      });

      this.selectedVariation = null;
      this.quantity = 1;
      this.productDetails = res;
      this.mainImage = res.images[0]?.image || catalogPhoto(res.productName);

      if (res.variations?.length) {
        this.selectedVariation = res.variations[0];
      }
    });
  }


  addToCart() {
    const userId = UserStorageService.getUserId();

    if (this.productDetails?.variations?.length && !this.selectedVariation) {
      this.snackbar.open('Please select an option!', 'Close', {duration:3000});
      return;
    }

    if (userId) {
      this.customerCartService
        .addToCartUser(userId, this.productId, this.selectedVariation?.variationId, this.quantity)
        .subscribe({next: () => {
          this.badge.refresh();
          this.snackbar.open('Product has been added to cart', 'Close', {duration:3000});
        }, error: err => this.snackbar.open(err.status === 409 ? 'Not enough stock for this quantity.' : 'Could not add this snack.', 'Close', {duration:3000})});
    } else {
      this.guestCartService
        .addToCartGuest(this.productId, this.selectedVariation?.variationId, this.quantity)
        .subscribe({next: () => {
          this.badge.refresh();
          this.snackbar.open('Product has been added to cart', 'Close', {duration:3000});
        }, error: err => this.snackbar.open(err.status === 409 ? 'Not enough stock for this quantity.' : 'Could not add this snack.', 'Close', {duration:3000})});
    }
  }

  addToFavorites() {
    if (!UserStorageService.getUserId()){this.snackbar.open("Sign in to save favorites.", "Close", {duration:3000});return;}
    this.customerFavoritesService.addToFavorites(UserStorageService.getUserId(), this.productId).subscribe((res) => {
      this.snackbar.open('Product has been added to favorites!', 'Close', {duration:3000});
    });
  }

  updateMainImage(image: string) {
    this.mainImage = image;
  }

  decreaseQuantity() {
    if (this.quantity > 1) {
      this.quantity --;
    }
  }

  increaseQuantity() {
    if (this.quantity < this.productDetails.quantity) {
      this.quantity++;
    }
  }
}
