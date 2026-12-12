import {inject, Injectable} from '@angular/core';
import {environment} from "../../../environments/environment";
import {HttpClient} from "@angular/common/http";

@Injectable({
  providedIn: 'root'
})
export class GeneralCategoriesService {

  private baseUrl = environment.apiUrl;

  httpClient = inject(HttpClient);

  constructor() { }

  getMainCategories() {
    return this.httpClient.get(this.baseUrl + `/general/categories/main-categories`);
  }

  getSubCategories() {
    return this.httpClient.get(this.baseUrl + `/general/categories/sub-categories`);
  }

}
