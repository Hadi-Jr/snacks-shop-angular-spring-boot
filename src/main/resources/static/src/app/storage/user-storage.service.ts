import { Injectable } from '@angular/core';

const TOKEN = "token";
const USER = "user";

@Injectable({
  providedIn: 'root'
})
export class UserStorageService {

  constructor() { }

  static saveToken(token:string){
    window.localStorage.removeItem(TOKEN);
    window.localStorage.setItem(TOKEN, token);
  }

  static saveUser(user: any) {
    window.localStorage.removeItem(USER);
    window.localStorage.setItem(USER, JSON.stringify(user));
  }

  static getUser() {
    return JSON.parse(localStorage.getItem(USER) as string);
  }

  static getToken() {
    return window.localStorage.getItem(TOKEN);
  }

  static getUserRole() {
    const user = this.getUser();
    if(user == null) {
      return "";
    }
    return user.userRole;
  }

  static getUserId() : string {
    const user = this.getUser();
    if(user == null) {
      return '';
    }
    return user.userId;
  }

  static isAdminLoggedIn():boolean {
    if (this.getToken() == null) {
      return false;
    }
    const userRole: string = this.getUserRole();
    return userRole == "ADMIN";
  }

  static isCustomerLoggedIn():boolean {
    if (this.getToken() == null) {
      return false;
    }
    const userRole : string = this.getUserRole();
    return userRole == "CUSTOMER";
  }

  static logout() {
    window.localStorage.removeItem(TOKEN);
    window.localStorage.removeItem(USER);
  }
}
