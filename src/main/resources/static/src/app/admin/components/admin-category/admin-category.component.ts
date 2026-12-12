import {Component, inject, OnInit} from '@angular/core';
import {GeneralCategoriesService} from "../../../general/services/general-categories.service";
import {AdminCategoryService} from "../../services/admin-category.service";
import {MatSnackBar} from "@angular/material/snack-bar";


@Component({
  selector: 'app-admin-category',
  templateUrl: './admin-category.component.html',
  styleUrls: ['./admin-category.component.css']
})
export class AdminCategoryComponent implements OnInit {

  allCategories: any[] = [];

  generalCategoryService = inject(GeneralCategoriesService);

  adminCategoryService = inject(AdminCategoryService);

  snackbar = inject(MatSnackBar);

  ngOnInit() {
    this.loadCategories();
  }

  loadCategories() {
    this.allCategories = [];
    this.generalCategoryService.getMainCategories().subscribe((res: any) => {
      this.allCategories.push(...res);
    });
    this.generalCategoryService.getSubCategories().subscribe((res: any) => {
      this.allCategories.push(...res);
    });

  }

  parentName(id:number | null){return this.allCategories.find(c=>c.categoryId===id)?.categoryName || 'Top level';}

  deleteCategory(categoryId: any) {
    if(!confirm("Delete this category?"))return;
    this.adminCategoryService.deleteCategory(categoryId).subscribe(() => {
      this.snackbar.open("Category has been deleted!", 'Close', {duration: 3000});
      this.loadCategories();
    }, () => this.snackbar.open("Move products and subcategories before deleting this category.", "Close", {duration:4000}));
  }
}
