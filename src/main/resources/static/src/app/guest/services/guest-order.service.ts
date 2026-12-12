import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {UserStorageService} from "../../storage/user-storage.service";

@Injectable({
  providedIn: 'root'
})
export class GuestOrderService {
  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  placeOrderAsGuest(orderData: any) {
    return this.httpClient.post(this.baseUrl + `/guest/order/place-order`, orderData,
      {withCredentials: true});
  }

  getGuestOrders() {
    return this.httpClient.get(this.baseUrl + `/guest/order/get-guest-order`,
      {withCredentials: true});
  }

  getOrderByOrderNumber(orderNumber: any) {
    return this.httpClient.get(this.baseUrl + `/guest/order/get-guest-order-by-number/${orderNumber}`,
      {withCredentials: true});
  }

}
