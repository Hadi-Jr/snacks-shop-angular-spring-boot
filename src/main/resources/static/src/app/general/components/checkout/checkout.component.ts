import {CartBadgeService} from '../../services/cart-badge.service';
import {Component, inject, OnInit} from '@angular/core';
import {FormBuilder, Validators} from '@angular/forms';
import {CustomerCartService} from '../../../customer/services/customer-cart.service';
import {CustomerOrderService} from '../../../customer/services/customer-order.service';
import {GuestCartService} from '../../../guest/services/guest-cart.service';
import {GuestOrderService} from '../../../guest/services/guest-order.service';
import {UserStorageService} from '../../../storage/user-storage.service';

@Component({
  selector: 'app-checkout',
  templateUrl: './checkout.component.html',
  styleUrls: ['./checkout.component.css']
})
export class CheckoutComponent implements OnInit {
  private customerCart = inject(CustomerCartService);
  private guestCart = inject(GuestCartService);
  private customerOrders = inject(CustomerOrderService);
  private guestOrders = inject(GuestOrderService);
  badge = inject(CartBadgeService);
  private forms = inject(FormBuilder);
  checkoutForm = this.forms.group({
    name: ['', Validators.required], email: ['', [Validators.required, Validators.email]],
    street: ['', Validators.required], city: ['', Validators.required], state: [''],
    zip: ['', Validators.required], country: ['', Validators.required], phone: ['']
  });
  cart: any;
  receipt: any;
  loading = true;
  submitting = false;
  error = '';

  ngOnInit() {
    this.loadCart();
  }

  loadCart() {
    const id = UserStorageService.getUserId();
    this.loading = true;
    this.error = '';
    (id ? this.customerCart.getUserCart(id) : this.guestCart.getGuestCart()).subscribe({
      next: cart => { this.cart = cart; this.loading = false; },
      error: () => { this.loading = false; this.error = 'Could not load your cart.'; }
    });
  }

  placeOrder() {
    if (this.submitting || this.receipt || this.checkoutForm.invalid || !this.cart?.cartItems.length) return;
    this.submitting = true;
    this.error = '';
    const delivery = {...this.checkoutForm.value, cartId: this.cart.cartId};
    const request = UserStorageService.getUserId() ? this.customerOrders.placeOrderAsCustomer(delivery)
      : this.guestOrders.placeOrderAsGuest(delivery);
    request.subscribe({
      next: receipt => { this.receipt = receipt; this.badge.refresh(); this.submitting = false; },
      error: err => {
        this.submitting = false;
        this.error = err.status === 409 ? 'Availability changed. Review your cart before trying again.'
          : err.status === 400 ? 'Check your email and delivery details.' : 'Could not confirm the order. You can try again.';
      }
    });
  }
}
