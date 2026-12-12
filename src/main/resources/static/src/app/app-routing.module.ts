import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import {AuthComponent} from "./authentication/components/authentication/auth.component";

import {UserStorageService} from './storage/user-storage.service';
import {inject} from '@angular/core';
import {Router} from '@angular/router';
const routes: Routes = [
  {path:'',pathMatch:'full',redirectTo:'general/homepage'},
  {path: "authentication", component: AuthComponent},
  {path: "customer", loadChildren: () => import('./customer/customer.module').then(m => m.CustomerModule)},
  {path: "admin", canMatch:[()=>UserStorageService.isAdminLoggedIn() || inject(Router).parseUrl("/authentication")], loadChildren: () => import('./admin/admin.module').then(m=>m.AdminModule)},
  {path: "guest", loadChildren: () => import('./guest/guest.module').then(m=> m.GuestModule)},
  {path: "general", loadChildren: () => import('./general/general.module').then(m => m.GeneralModule)}
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
