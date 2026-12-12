import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {UserStorageService} from "../../storage/user-storage.service";

@Injectable({
  providedIn: 'root'
})
export class AdminUserService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  getTotalCustomers() {
    return this.httpClient.get(this.baseUrl + `/admin/user/total-customers`,
      {headers: this.createAuthorizationHeader()});
  }

  createAuthorizationHeader() {
    return new HttpHeaders().set('Authorization', 'Bearer ' + UserStorageService.getToken());
  }
}
