import {CartBadgeService} from '../../../general/services/cart-badge.service';
import {Component, inject, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from "@angular/forms";
import {Router} from "@angular/router";
import {AuthenticationService} from "../../services/authentication.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {UserStorageService} from "../../../storage/user-storage.service";

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit{

  loginForm !: FormGroup;

  router = inject(Router);

  formBuilder = inject(FormBuilder);

  authService = inject(AuthenticationService);

  snackBar = inject(MatSnackBar);

  ngOnInit() {
    this.loginForm = this.formBuilder.group({
      username: [null, Validators.required],
      password: [null, Validators.required]
    });
  }

  badge=inject(CartBadgeService);
  login() {
    this.authService.login(this.loginForm.value).subscribe((res: any) => {
      this.snackBar.open('Welcome back ' + this.loginForm.value?.username.toUpperCase(), 'Close', {duration: 3000});

      if (res.userId != null) {
        const userInfo = {
          userId : res.userId,
          userRole : res.userRole
        };

        UserStorageService.saveUser(userInfo);
        UserStorageService.saveToken(res.token);
        if (!UserStorageService.isAdminLoggedIn()) this.badge.refresh();
      }

      if(UserStorageService.isAdminLoggedIn()) {
        this.router.navigateByUrl("/admin/dashboard");
      } else {
        this.router.navigateByUrl("/general/products");
      }
    }, error => {
      this.snackBar.open('Invalid username or password', 'Close', {duration: 3000});
    });
  }

}
