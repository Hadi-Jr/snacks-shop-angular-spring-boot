import {catalogPhoto} from '../../../general/catalog-photo';
import {Component, inject, OnInit} from '@angular/core';
import {CustomerFavoritesService} from "../../services/customer-favorites.service";
import {UserStorageService} from "../../../storage/user-storage.service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-favorites',
  templateUrl: './favorites.component.html',
  styleUrls: ['../../../general/components/cart/cart-list.css', './favorites.component.css']
})
export class FavoritesComponent implements OnInit{

  customerFavoritesService = inject(CustomerFavoritesService);

  favorites : any[] = [];

  snackbar = inject(MatSnackBar);

  ngOnInit() {
    this.getFavorites();
  }

  getFavorites() {
    this.favorites = [];
    this.customerFavoritesService.getFavorites(UserStorageService.getUserId()).subscribe((res: any) => {

      this.favorites = res.map((favorite: any) => {
        const product = favorite.favoriteProduct;

        if (product?.mainImage?.image) {
          const image = product.mainImage.image;
          product.mainImage.image = image.startsWith('aHR0') ? atob(image) : 'data:image/jpeg;base64,' + image;
        }

        if (product && !product.mainImage?.image) product.mainImage = {image: catalogPhoto(product.productName)};
        return product;
      });

    });
  }

  removeProductFromFavorites(productId: any) {
    this.customerFavoritesService.removeProductFromFavorites(UserStorageService.getUserId(), productId).subscribe(() => {
      this.getFavorites();
      this.snackbar.open('Product has been removed from favorites!', 'Close', {duration:3000});
    });
  }
}
