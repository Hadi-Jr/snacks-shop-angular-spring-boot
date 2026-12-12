import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { ReactiveFormsModule } from '@angular/forms';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { MatInputModule } from '@angular/material/input';
import { MatButtonModule } from '@angular/material/button';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatCardModule } from '@angular/material/card';
import { MatToolbarModule } from '@angular/material/toolbar';
import { MatIconModule } from '@angular/material/icon';
import { AppComponent } from "./app.component";
import { SignupComponent } from "./authentication/components/signup/signup.component";
import { LoginComponent } from "./authentication/components/login/login.component";
import { AppRoutingModule } from "./app-routing.module";
import { MatDatepickerModule } from "@angular/material/datepicker";
import { HttpClient, HttpClientModule } from "@angular/common/http";
import { MatNativeDateModule } from "@angular/material/core";
import { MatListModule } from "@angular/material/list";
import { MatDividerModule } from "@angular/material/divider";
import { AuthComponent } from './authentication/components/authentication/auth.component';
import { MatSnackBar, MatSnackBarModule } from "@angular/material/snack-bar";
import { GeneralModule } from "./general/general.module";
import { AdminModule } from "./admin/admin.module";

@NgModule({
  declarations: [
    AppComponent,
    SignupComponent,
    LoginComponent,
    AuthComponent
  ],
  imports: [
    BrowserModule,
    AppRoutingModule,
    ReactiveFormsModule,
    BrowserAnimationsModule,
    HttpClientModule,
    MatInputModule,
    MatButtonModule,
    MatFormFieldModule,
    MatCardModule,
    MatToolbarModule,
    MatIconModule,
    MatDatepickerModule,
    MatNativeDateModule,
    MatListModule,
    MatDividerModule,
    MatSnackBarModule,
    GeneralModule,
    AdminModule
  ],
  providers: [HttpClient],
  bootstrap: [AppComponent]
})
export class AppModule { }
