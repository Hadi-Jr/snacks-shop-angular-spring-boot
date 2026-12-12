import {Component, inject, OnInit} from '@angular/core';
import {CustomerOrderService} from "../../../customer/services/customer-order.service";
import {GuestOrderService} from "../../../guest/services/guest-order.service";
import {UserStorageService} from "../../../storage/user-storage.service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-order',
  templateUrl: './order.component.html',
  styleUrls: ['./order.component.css']
})
export class OrderComponent implements OnInit{

  customerOrderService = inject(CustomerOrderService);

  guestOrderService = inject(GuestOrderService);

  orders : any[] = [];

  orderNr: any;

  loading = false;
  error = false;
  hasSearched = false;

  snackbar = inject(MatSnackBar);


  ngOnInit() {
    if (UserStorageService.getUserId()) {
      this.getOrders();
    }
  }

  getOrders() {
    const userId = UserStorageService.getUserId();
    this.orders = [];

    this.loading=true; this.error=false;
    this.customerOrderService.getCustomerOrder(userId).subscribe((res: any) => {
      this.orders = res; this.loading=false;
    },()=>{this.loading=false;this.error=true;});
  }

  getOrderByOrderNumber() {
    this.orders = [];
    this.hasSearched = true;

    this.guestOrderService.getOrderByOrderNumber(this.orderNr).subscribe((res: any) => {
      this.orders.push(res);
    }, error => {
      this.snackbar.open("Your order number is wrong, please recheck it", 'Close', {duration: 3000});
    });
  }

  protected readonly UserStorageService = UserStorageService;
}
