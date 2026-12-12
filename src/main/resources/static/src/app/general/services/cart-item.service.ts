import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {UserStorageService} from "../../storage/user-storage.service";
import {HttpClient, HttpHeaders} from "@angular/common/http";

@Injectable({
  providedIn: 'root'
})
export class CartItemService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  private options() {
    const token = UserStorageService.getToken();
    const headers = token ? new HttpHeaders().set("Authorization", "Bearer " + token) : new HttpHeaders();
    return {headers, withCredentials: true};
  }

  removeItem(cartItemId: any) {
    return this.httpClient.delete(this.baseUrl + `/general/cartItem/remove-item/${cartItemId}`, this.options());
  }

  increaseQuantity(cartItemId: any) {
    return this.httpClient.post(this.baseUrl + `/general/cartItem/increase-quantity/${cartItemId}`, null, this.options());
  }

  decreaseQuantity(cartItemId: any, cartId: any) {
    return this.httpClient.post(this.baseUrl + `/general/cartItem/decrease-quantity/${cartItemId}`, null, this.options());
  }
}
