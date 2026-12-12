import {CartBadgeService} from '../../services/cart-badge.service';
import {TestBed} from '@angular/core/testing';
import {FormBuilder} from '@angular/forms';
import {Subject} from 'rxjs';
import {CheckoutComponent} from './checkout.component';
import {CustomerCartService} from '../../../customer/services/customer-cart.service';
import {CustomerOrderService} from '../../../customer/services/customer-order.service';
import {GuestCartService} from '../../../guest/services/guest-cart.service';
import {GuestOrderService} from '../../../guest/services/guest-order.service';
import {UserStorageService} from '../../../storage/user-storage.service';

describe('Guest checkout', () => {
  const delivery = {name: 'Demo Shopper', email: 'demo@example.test', street: '1 Market St',
    city: 'Sofia', zip: '1000', country: 'Bulgaria'};
  let checkout: CheckoutComponent;
  let orders: jasmine.SpyObj<GuestOrderService>;
  let response: Subject<any>;

  beforeEach(() => {
    response = new Subject();
    orders = jasmine.createSpyObj('GuestOrderService', ['placeOrderAsGuest']);
    orders.placeOrderAsGuest.and.returnValue(response);
    spyOn(UserStorageService, 'getUserId').and.returnValue('');
    TestBed.configureTestingModule({providers: [{provide:CartBadgeService,useValue:{refresh:()=>{}}},
      FormBuilder, {provide: GuestOrderService, useValue: orders},
      {provide: GuestCartService, useValue: {}}, {provide: CustomerCartService, useValue: {}},
      {provide: CustomerOrderService, useValue: {}}
    ]});
    checkout = TestBed.runInInjectionContext(() => new CheckoutComponent());
    checkout.cart = {cartId: 7, cartItems: [{quantity: 1}]};
  });

  it('requires delivery details and sends a completed cart only once', () => {
    checkout.placeOrder();
    expect(orders.placeOrderAsGuest).not.toHaveBeenCalled();
    checkout.checkoutForm.patchValue(delivery);
    checkout.placeOrder();
    checkout.placeOrder();
    expect(orders.placeOrderAsGuest).toHaveBeenCalledWith(jasmine.objectContaining({...delivery, cartId: 7}));
    response.next({orderNumber: 'DEMO-1', totalAmount: 2.4});
    checkout.placeOrder();
    expect(orders.placeOrderAsGuest).toHaveBeenCalledTimes(1);
    expect(checkout.receipt.totalAmount).toBe(2.4);
  });

  it('keeps the form available when stock changes during checkout', () => {
    checkout.checkoutForm.patchValue(delivery);
    checkout.placeOrder();
    response.error({status: 409});
    expect(checkout.submitting).toBeFalse();
    expect(checkout.receipt).toBeUndefined();
    expect(checkout.error).toContain('Availability changed');
    expect(checkout.checkoutForm.value.email).toBe(delivery.email);
  });
});
