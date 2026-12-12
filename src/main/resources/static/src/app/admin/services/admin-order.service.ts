import {inject, Injectable} from '@angular/core';
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {UserStorageService} from "../../storage/user-storage.service";
import {environment} from "../../../environments/environment";

export interface Dashboard {
 customers:number; products:number; orders:number; revenue:number; months:{month:string,revenue:number}[];
 pending:number; lowStock:number; soldOut:number; recentOrders:string[]; bestsellers:[string,number][];
}
@Injectable({
  providedIn: 'root'
})
export class AdminOrderService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  getDashboard() {
    return this.httpClient.get<Dashboard>(
      this.baseUrl + '/admin/order/dashboard', {headers: this.createAuthorizationHeader()});
  }

  getRevenue() {
    return this.httpClient.get(this.baseUrl + `/admin/order/total-revenue`,
      {headers: this.createAuthorizationHeader()});
  }

  getTotalOrders() {
    return this.httpClient.get(this.baseUrl + `/admin/order/total-orders`,
      {headers: this.createAuthorizationHeader()});
  }

  getAllOrders() {
    return this.httpClient.get(this.baseUrl + `/admin/order/all-orders`,
      {headers: this.createAuthorizationHeader()});
  }

  createAuthorizationHeader() {
    return new HttpHeaders().set('Authorization', 'Bearer ' + UserStorageService.getToken());
  }
  setStatus(id:number,status:string){
    return this.httpClient.put(this.baseUrl+'/admin/order/'+id+'/status/'+status,null,{headers:this.createAuthorizationHeader()});
  }
}
