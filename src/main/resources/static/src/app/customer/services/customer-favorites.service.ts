import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {UserStorageService} from "../../storage/user-storage.service";

@Injectable({
  providedIn: 'root'
})
export class CustomerFavoritesService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  addToFavorites(userId: any, productId: any) {
    return this.httpClient.get(this.baseUrl + `/customer/favorites/add-to-favorite/${userId}/${productId}`,
      {headers: this.createAuthorizationHeader()})
  }

  getFavorites(userId: any) {
    return this.httpClient.get(this.baseUrl + `/customer/favorites/get-favorites/${userId}`,
      {headers: this.createAuthorizationHeader()})
  }

  removeProductFromFavorites(userId: any, productId: any) {
    return this.httpClient.delete(this.baseUrl + `/customer/favorites/delete-favorite/${userId}/${productId}`,
      {headers: this.createAuthorizationHeader()});
  }

  createAuthorizationHeader() {
    return new HttpHeaders().set('Authorization', 'Bearer ' + UserStorageService.getToken());
  }
}
