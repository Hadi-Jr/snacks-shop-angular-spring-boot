import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import {GeneralProductsComponent} from "./components/general-products/general-products.component";
import {GeneralCategoriesComponent} from "./components/general-categories/general-categories.component";
import {CategoryProductsComponent} from "./components/category-products/category-products.component";
import {ProductDetailsComponent} from "./components/product-details/product-details.component";
import {CartComponent} from "./components/cart/cart.component";
import {OrderComponent} from "./components/order/order.component";
import {CheckoutComponent} from "./components/checkout/checkout.component";
import {HomepageComponent} from "./components/homepage/homepage.component";

const routes: Routes = [
  {path: "", component: HomepageComponent},
  {path: "homepage", component: HomepageComponent},
  {path: "products", component: GeneralProductsComponent},
  {path: "categories", component: GeneralCategoriesComponent},
  {path: "categories/:categoryId", component: GeneralCategoriesComponent},
  {path: "category-products/:categoryId", component: GeneralCategoriesComponent},
  {path: "product-details/:productId", component: ProductDetailsComponent},
  {path: "checkout", component: CheckoutComponent},
  {path: "order", component: OrderComponent},
  {path: "cart", component: CartComponent}
];

@NgModule({
  imports: [RouterModule.forChild(routes)],
  exports: [RouterModule]
})
export class GeneralRoutingModule { }
