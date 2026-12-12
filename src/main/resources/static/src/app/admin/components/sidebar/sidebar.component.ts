import {Component, inject} from '@angular/core';
import {UserStorageService} from "../../../storage/user-storage.service";
import {Router} from "@angular/router";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-sidebar',
  templateUrl: './sidebar.component.html',
  styleUrls: ['./sidebar.component.css']
})
export class SidebarComponent {

  expanded = false;

  router = inject(Router);

  snackbar = inject(MatSnackBar);

  logout() {
    UserStorageService.logout();
    this.snackbar.open("You have been logged out", 'Close', {duration: 3000});
    this.router.navigateByUrl("/general/homepage");
  }

}
