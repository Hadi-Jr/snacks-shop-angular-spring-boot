import { NgModule } from '@angular/core';
import { CommonModule } from '@angular/common';

import { CustomerRoutingModule } from './customer-routing.module';
import { FavoritesComponent } from './components/favorites/favorites.component';
import {FormsModule} from "@angular/forms";
import {MatButtonModule} from "@angular/material/button";


@NgModule({
  declarations: [
    FavoritesComponent
  ],
    imports: [
        CommonModule,
        CustomerRoutingModule,
        FormsModule,
        MatButtonModule
    ]
})
export class CustomerModule { }
