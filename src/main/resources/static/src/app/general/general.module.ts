import {WordmarkComponent} from './components/wordmark/wordmark.component';
import { NgModule } from '@angular/core';
import {CommonModule, NgOptimizedImage} from '@angular/common';

import { GeneralRoutingModule } from './general-routing.module';
import { ToolbarComponent } from './components/toolbar/toolbar.component';
import {MatToolbarModule} from "@angular/material/toolbar";
import {MatIconModule} from "@angular/material/icon";
import { GeneralProductsComponent } from './components/general-products/general-products.component';
import {MatButtonModule} from "@angular/material/button";
import {MatProgressSpinnerModule} from "@angular/material/progress-spinner";
import { GeneralCategoriesComponent } from './components/general-categories/general-categories.component';
import { CategoryProductsComponent } from './components/category-products/category-products.component';
import { ProductDetailsComponent } from './components/product-details/product-details.component';
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import {MatListModule} from "@angular/material/list";
import { FooterComponent } from './components/footer/footer.component';
import { SecToolbarComponent } from './components/sec-tootbar/sec-toolbar.component';
import {MatMenuModule} from "@angular/material/menu";
import { CartComponent } from './components/cart/cart.component';
import { OrderComponent } from './components/order/order.component';
import { CheckoutComponent } from './components/checkout/checkout.component';
import { HomepageComponent } from './components/homepage/homepage.component';


import {ProductCardComponent} from './components/product-card/product-card.component';
@NgModule({
  declarations: [WordmarkComponent, ProductCardComponent,
    ToolbarComponent,
    GeneralProductsComponent,
    GeneralCategoriesComponent,
    CategoryProductsComponent,
    ProductDetailsComponent,
    FooterComponent,
    SecToolbarComponent,
    CartComponent,
    OrderComponent,
    CheckoutComponent,
    HomepageComponent
  ],
    exports: [
        ToolbarComponent,
        FooterComponent,
        SecToolbarComponent
    ],
  imports: [
    CommonModule,
    GeneralRoutingModule,
    MatToolbarModule,
    MatIconModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    NgOptimizedImage,
    FormsModule,
    MatListModule,
    MatMenuModule,
    ReactiveFormsModule,
  ]
})
export class GeneralModule { }
