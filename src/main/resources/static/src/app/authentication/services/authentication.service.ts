import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient} from "@angular/common/http";

@Injectable({
  providedIn: 'root'
})
export class AuthenticationService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  signUp(signupData : any) {
    return this.httpClient.post(this.baseUrl + "/signup", signupData);
  }

  login(loginData : any) {
    return this.httpClient.post(this.baseUrl + "/login", loginData);
  }
}
