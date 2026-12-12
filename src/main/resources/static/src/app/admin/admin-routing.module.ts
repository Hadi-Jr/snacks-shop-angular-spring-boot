import {UserStorageService} from '../storage/user-storage.service';
import {inject} from '@angular/core';
import {Router} from '@angular/router';
import {DirectoryComponent} from './components/directory/directory.component';
import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import {DashboardComponent} from "./components/dashboard/dashboard.component";
import {ProductsComponent} from "./components/products/products.component";
import {AddProductComponent} from "./components/products/add-product/add-product.component";
import {UpdateProductComponent} from "./components/products/update-product/update-product.component";
import {AdminCategoryComponent} from "./components/admin-category/admin-category.component";
import {AddCategoryComponent} from "./components/admin-category/add-category/add-category.component";
import {UpdateCategoryComponent} from "./components/admin-category/update-category/update-category.component";
import {AdminOrdersComponent} from "./components/admin-orders/admin-orders.component";

const routes: Routes = [
  {path:'brands',component:DirectoryComponent,data:{mode:'brands'}},
  {path:'customers',component:DirectoryComponent,data:{mode:'customers'}},
  {path: "dashboard", component: DashboardComponent},
  {path: "products", component: ProductsComponent},
  {path: "add-product", component: AddProductComponent},
  {path: "update-product/:productId", component: UpdateProductComponent},
  {path: "categories", component: AdminCategoryComponent},
  {path: "add-category", component: AddCategoryComponent},
  {path: "update-category/:categoryId", component: UpdateCategoryComponent},
  {path: "orders", component: AdminOrdersComponent}
];

@NgModule({
  imports: [RouterModule.forChild(routes.map(route=>({...route,canActivate:[()=>UserStorageService.isAdminLoggedIn() || inject(Router).parseUrl('/authentication')]})))],
  exports: [RouterModule]
})
export class AdminRoutingModule { }
