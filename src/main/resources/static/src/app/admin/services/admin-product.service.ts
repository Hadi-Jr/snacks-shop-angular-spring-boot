import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {UserStorageService} from "../../storage/user-storage.service";

@Injectable({
  providedIn: 'root'
})
export class AdminProductService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  addProduct(productData: any) {
    return this.httpClient.post(this.baseUrl + `/admin/products/add-product`, productData,
      {headers: this.createAuthorizationHeader()});
  }

  getTotalProducts() {
    return this.httpClient.get(this.baseUrl + `/admin/products/total-product`,
      {headers: this.createAuthorizationHeader()});
  }

  getProductBySku(sku: any) {
    return this.httpClient.get(this.baseUrl + `/admin/products/get-product-by-sku/${sku}`
    ,{headers: this.createAuthorizationHeader()});
  }

  updateProduct(productData: any) {
    return this.httpClient.post(this.baseUrl + `/admin/products/update-product`, productData,
      {headers: this.createAuthorizationHeader()});
  }

  getAllProducts() {
    return this.httpClient.get(this.baseUrl + `/admin/products/all-products`,
      {headers: this.createAuthorizationHeader()});
  }

  deleteProduct(productId: any) {
    return this.httpClient.delete(this.baseUrl + `/admin/products/delete-product/${productId}`,
      {headers: this.createAuthorizationHeader()});
  }

  createAuthorizationHeader() {
    return new HttpHeaders().set('Authorization', 'Bearer ' + UserStorageService.getToken());
  }
  removeImage(id:number,imageId:number){
    return this.httpClient.delete(this.baseUrl+'/admin/products/'+id+'/images/'+imageId,{headers:this.createAuthorizationHeader()});
  }
  brands(){return this.httpClient.get<string[]>(this.baseUrl+'/admin/directory/brands',{headers:this.createAuthorizationHeader()});}
}
