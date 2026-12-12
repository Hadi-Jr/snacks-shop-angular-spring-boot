import {CartBadgeService} from '../../services/cart-badge.service';
import {Component, inject} from '@angular/core';
import {UserStorageService} from "../../../storage/user-storage.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {Router} from "@angular/router";

@Component({
  selector: 'app-toolbar',
  templateUrl: './toolbar.component.html',
  styleUrls: ['./toolbar.component.css']
})
export class ToolbarComponent {

  protected readonly UserStorageService = UserStorageService;

  badge = inject(CartBadgeService);
  router = inject(Router);

  snackbar = inject(MatSnackBar);

  searchProducts(term: string) {
    this.router.navigate(["/general/products"], {queryParams: {q: term.trim()}});
  }

  handleAuthAction() {
    if (UserStorageService.getUserId()) {
      this.logout();
    } else {
      this.router.navigate(['/authentication']);
    }
  }

  logout() {
    UserStorageService.logout();
    this.badge.refresh();
    this.snackbar.open("You have been logged out", 'Close', {duration: 3000});
    this.router.navigateByUrl("/guest/homepage");
  }
}
