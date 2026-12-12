import {DirectoryComponent} from './components/directory/directory.component';
import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { AdminRoutingModule } from './admin-routing.module';
import { SidebarComponent } from './components/sidebar/sidebar.component';
import { DashboardComponent } from './components/dashboard/dashboard.component';
import { ProductsComponent } from './components/products/products.component';
import {MatButtonModule} from "@angular/material/button";
import {MatProgressSpinnerModule} from "@angular/material/progress-spinner";
import {FormsModule, ReactiveFormsModule} from "@angular/forms";
import { AddProductComponent } from './components/products/add-product/add-product.component';
import {MatIconModule} from "@angular/material/icon";
import {CdkDragPlaceholder} from "@angular/cdk/drag-drop";
import { UpdateProductComponent } from './components/products/update-product/update-product.component';
import { AdminCategoryComponent } from './components/admin-category/admin-category.component';
import { AddCategoryComponent } from './components/admin-category/add-category/add-category.component';
import { UpdateCategoryComponent } from './components/admin-category/update-category/update-category.component';
import { AdminOrdersComponent } from './components/admin-orders/admin-orders.component';

@NgModule({
  declarations: [DirectoryComponent,
    SidebarComponent,
    DashboardComponent,
    ProductsComponent,
    AddProductComponent,
    UpdateProductComponent,
    AdminCategoryComponent,
    AddCategoryComponent,
    UpdateCategoryComponent,
    AdminOrdersComponent
  ],
  exports: [
    SidebarComponent
  ],
  imports: [
    CommonModule,
    AdminRoutingModule,
    MatButtonModule,
    MatProgressSpinnerModule,
    FormsModule,
    ReactiveFormsModule,
    MatIconModule,
    CdkDragPlaceholder
  ]
})
export class AdminModule { }
