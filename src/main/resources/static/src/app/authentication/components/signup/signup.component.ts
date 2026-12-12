import {Component, EventEmitter, inject, OnInit, Output} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from "@angular/forms";
import {Router} from "@angular/router";
import {AuthenticationService} from "../../services/authentication.service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-signup',
  templateUrl: './signup.component.html',
  styleUrls: ['./signup.component.css']
})
export class SignupComponent implements OnInit{

  signupForm!: FormGroup;

  router = inject(Router);

  formBuilder = inject(FormBuilder);

  authService = inject(AuthenticationService);

  snackBar = inject(MatSnackBar);

  @Output() switchToLogin = new EventEmitter<void>();

  ngOnInit(): void {
    this.signupForm = this.formBuilder.group({
      username : [null, Validators.required],
      password: [null, Validators.required],
      email: [null, [Validators.required, Validators.email]],
      dateOfBirth: [null, Validators.required],
      fullName: [null, Validators.required]
    });
  }

  signup() {
    this.authService.signUp(this.signupForm.value).subscribe(() => {
      this.snackBar.open("You signed up successfully", 'Close', {duration: 2000});
      this.switchToLogin.emit();
    }, error => {
      this.snackBar.open("Username is already taken!", 'Close', {duration: 2000});
    })
  }
}
