import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {UserStorageService} from "../../storage/user-storage.service";

@Injectable({
  providedIn: 'root'
})
export class CustomerOrderService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  placeOrderAsCustomer(orderData: any) {
    return this.httpClient.post(this.baseUrl + `/customer/order/place-order`, orderData,
      {headers: this.createAuthorizationHeader()});
  }

  getCustomerOrder(userId: any) {
    return this.httpClient.get(this.baseUrl + `/customer/order/get-customer-order/${userId}`,
      {headers: this.createAuthorizationHeader()});
  }

  createAuthorizationHeader() {
    return new HttpHeaders().set('Authorization', 'Bearer ' + UserStorageService.getToken());
  }
}
