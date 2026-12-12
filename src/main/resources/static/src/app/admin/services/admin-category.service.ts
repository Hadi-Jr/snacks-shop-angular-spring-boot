import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient, HttpHeaders} from "@angular/common/http";
import {UserStorageService} from "../../storage/user-storage.service";

@Injectable({
  providedIn: 'root'
})
export class AdminCategoryService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  addCategory(categoryData: any) {
    return this.httpClient.post(this.baseUrl + `/admin/category/add-category`, categoryData,
      {headers: this.createAuthorizationHeader()});
  }

  getCategory(categoryId: any) {
    return this.httpClient.get(this.baseUrl +`/admin/category/get-category/${categoryId}`,
      {headers: this.createAuthorizationHeader()});
  }

  updateCategory(id: number, categoryData: any) {
    return this.httpClient.post(this.baseUrl + `/admin/category/update-category/${id}`, categoryData,
      {headers: this.createAuthorizationHeader()});
  }

  deleteCategory(categoryId: any) {
    return this.httpClient.delete(this.baseUrl + `/admin/category/delete-category/${categoryId}`,
      {headers: this.createAuthorizationHeader()});
  }

  createAuthorizationHeader() {
    return new HttpHeaders().set('Authorization', 'Bearer ' + UserStorageService.getToken());
  }
}
