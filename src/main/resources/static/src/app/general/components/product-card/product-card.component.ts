import {Component, Input, inject} from '@angular/core';
import {GuestCartService} from '../../../guest/services/guest-cart.service';
import {CustomerCartService} from '../../../customer/services/customer-cart.service';
import {UserStorageService} from '../../../storage/user-storage.service';
import {CartBadgeService} from '../../services/cart-badge.service';

@Component({selector:'app-product-card',templateUrl:'./product-card.component.html'})
export class ProductCardComponent {
  @Input() product: any;
  quantity = 1;
  busy = false;
  message = '';
  guest = inject(GuestCartService);
  customer = inject(CustomerCartService);
  badge = inject(CartBadgeService);
  add() {
    if (this.busy || this.quantity > this.product.quantity || this.product.unavailable) return;
    this.busy = true;
    const user = UserStorageService.getUserId();
    const request = user ? this.customer.addToCartUser(user,this.product.id,null,this.quantity)
                         : this.guest.addToCartGuest(this.product.id,null,this.quantity);
    request.subscribe({next: () => {this.message = 'Added to cart'; this.busy = false; this.badge.refresh();},
      error: err => {this.busy = false; this.message = err.status === 409 ? 'Stock limit reached' : 'Could not add snack';}});
  }
}