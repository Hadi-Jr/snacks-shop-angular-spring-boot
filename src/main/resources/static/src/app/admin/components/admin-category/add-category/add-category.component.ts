import {Component, inject, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from "@angular/forms";
import {GeneralCategoriesService} from "../../../../general/services/general-categories.service";
import {AdminCategoryService} from "../../../services/admin-category.service";
import {MatSnackBar} from "@angular/material/snack-bar";

@Component({
  selector: 'app-add-category',
  templateUrl: './add-category.component.html'
})
export class AddCategoryComponent implements OnInit{
  categoryForm !: FormGroup;

  allCategories: any[] = [];

  generalCategoryService = inject(GeneralCategoriesService);

  fb = inject(FormBuilder);

  adminCategoryService = inject(AdminCategoryService);

  snackbar = inject(MatSnackBar);

  ngOnInit(): void {
    this.loadCategories();
    this.categoryForm = this.fb.group({
      categoryName: ['', Validators.required],
      categoryUrl: ['', Validators.required],
      parentCategoryId: ['']
    });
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

  addCategory(): void {
    const formData = this.categoryForm.value;

    const categoryData = {
      categoryName: formData.categoryName,
      categoryUrl: formData.categoryUrl,
      parentCategoryId: formData.parentCategoryId
    };


    this.adminCategoryService.addCategory(categoryData).subscribe(() => {
      this.snackbar.open("Category has been added!", 'Close', {duration: 3000});
      this.categoryForm.reset();
        this.loadCategories();
    });
  }
}
