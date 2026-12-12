import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient} from "@angular/common/http";

@Injectable({
  providedIn: 'root'
})
export class CategoryProductsService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  getCategoryProducts(categoryId: any) {
    return this.httpClient.get(this.baseUrl + `/general/products/category-products/${categoryId}`);
  }
}
