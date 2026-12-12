import {CartBadgeService} from '../../services/cart-badge.service';
import {catalogPhoto} from '../../catalog-photo';
import {Component, inject, OnInit} from '@angular/core';
import {MatSnackBar} from "@angular/material/snack-bar";
import {UserStorageService} from "../../../storage/user-storage.service";
import {CartItemService} from "../../services/cart-item.service";
import {CustomerCartService} from "../../../customer/services/customer-cart.service";
import {GuestCartService} from "../../../guest/services/guest-cart.service";

@Component({
  selector: 'app-cart',
  templateUrl: './cart.component.html',
  styleUrls: ['./cart-list.css', './cart.component.css']
})
export class CartComponent implements OnInit{

  badge = inject(CartBadgeService);
  snackbar = inject(MatSnackBar);
  loading = true;
  loadFailed = false;

  cartItemService = inject(CartItemService);

  cart: any;

  cartItems: any[] = [];

  customerCartService = inject(CustomerCartService);

  guestCartService = inject(GuestCartService);

  ngOnInit() {
    this.getCart();
  }

  getCart() {
    this.loading = true;
    this.loadFailed = false;
    const userId = UserStorageService.getUserId();
    const request = userId ? this.customerCartService.getUserCart(userId) : this.guestCartService.getGuestCart();
    request.subscribe({
      next: (res: any) => {
        this.cart = res;
        this.badge.refresh();
        this.cartItems = res.cartItems.map((item: any) => {
          const image = item.returnedImage;
          if (image) item.returnedImage = image.startsWith('aHR0') ? atob(image) : 'data:image/jpeg;base64,' + image;
          else item.returnedImage = catalogPhoto(item.productName);
          return item;
        });
        this.loading = false;
      },
      error: () => {
        this.loading = false;
        this.loadFailed = true;
      }
    });
  }

  removeCartItem(cartItemId: any) {
    this.cartItemService.removeItem(cartItemId).subscribe(res => {
      this.getCart();
    }, err => this.snackbar.open(err.status === 409 ? "Not enough stock." : "Cart update failed.", "Close", {duration:3000}));
  }

  increaseQuantity(cartItemId: any) {
    this.cartItemService.increaseQuantity(cartItemId).subscribe(res => {
      this.getCart();
    }, err => this.snackbar.open(err.status === 409 ? "Not enough stock." : "Cart update failed.", "Close", {duration:3000}));
  }

  decreaseQuantity(cartItemId: any, cartId: any) {
    this.cartItemService.decreaseQuantity(cartItemId, cartId).subscribe(res => {
      this.getCart();
    }, err => this.snackbar.open(err.status === 409 ? "Not enough stock." : "Cart update failed.", "Close", {duration:3000}));
  }


  atLimit(item:any) {
    return this.cartItems.filter(line=>line.productId===item.productId).reduce((sum,line)=>sum+line.orderVolume,0)>=item.stock;
  }
  get unitCount(){return this.cartItems.reduce((sum,line)=>sum+line.orderVolume,0); }
}
