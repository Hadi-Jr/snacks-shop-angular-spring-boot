import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {UserStorageService} from "../../storage/user-storage.service";

@Injectable({
  providedIn: 'root'
})
export class CustomerCartService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  addToCartUser(userId: any, productId: any, variationId: any, quantity: any) {
    return this.httpClient.post(this.baseUrl + `/customer/cart/add-to-cart/${userId}/${productId}/${quantity}` + (variationId == null ? "" : `?variationId=${variationId}`), null,
      {headers: this.createAuthorizationHeader()});
  }

  getUserCart(userId: any) {
    return this.httpClient.get(this.baseUrl + `/customer/cart/get-user-cart/${userId}`,
      {headers: this.createAuthorizationHeader()});
  }

  createAuthorizationHeader() {
    return new HttpHeaders().set('Authorization', 'Bearer ' + UserStorageService.getToken());
  }
}
