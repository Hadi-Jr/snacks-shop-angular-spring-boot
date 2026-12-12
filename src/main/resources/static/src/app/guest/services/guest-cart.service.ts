import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient} from "@angular/common/http";

@Injectable({
  providedIn: 'root'
})
export class GuestCartService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  addToCartGuest(productId: any, variationId: any, quantity: any) {
    return this.httpClient.post(this.baseUrl + `/guest/cart/add-to-cart/${productId}/${quantity}` + (variationId == null ? "" : `?variationId=${variationId}`), null,
      { withCredentials: true });
  }

  getGuestCart() {
    return this.httpClient.get(this.baseUrl + `/guest/cart/get-guest-cart`,
      { withCredentials: true });
  }
}
