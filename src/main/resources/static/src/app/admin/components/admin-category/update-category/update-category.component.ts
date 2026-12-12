import {Component, inject, OnInit} from '@angular/core';
import {FormBuilder, FormGroup, Validators} from "@angular/forms";
import {GeneralCategoriesService} from "../../../../general/services/general-categories.service";
import {AdminCategoryService} from "../../../services/admin-category.service";
import {MatSnackBar} from "@angular/material/snack-bar";
import {ActivatedRoute} from "@angular/router";

@Component({
  selector: 'app-update-category',
  templateUrl: './update-category.component.html'
})
export class UpdateCategoryComponent implements OnInit{

  categoryForm !: FormGroup;

  allCategories: any[] = [];

  generalCategoryService = inject(GeneralCategoriesService);

  fb = inject(FormBuilder);

  adminCategoryService = inject(AdminCategoryService);

  categoryId: any;

  category: any;

  snackbar = inject(MatSnackBar);

  activatedRoute = inject(ActivatedRoute);

  ngOnInit(): void {

    this.activatedRoute.paramMap.subscribe(params => {
      this.categoryId = params.get("categoryId");
      this.getCategory(this.categoryId);
    });

    this.categoryForm = this.fb.group({
      categoryName: ['', Validators.required],
      categoryUrl: [''],
      parentCategoryId: [null]
    });
    this.loadCategories();
  }

  loadCategories() {
    this.allCategories = [];
    for (const request of [this.generalCategoryService.getMainCategories(),this.generalCategoryService.getSubCategories()]) {
      request.subscribe((rows:any)=>this.allCategories.push(...rows.filter((c:any)=>c.categoryId!==Number(this.categoryId))));
    }


  }

  getCategory(categoryId: any) {
    this.adminCategoryService.getCategory(categoryId).subscribe((res: any) => {
      this.category = res;

      this.categoryForm.patchValue({
        categoryName: res.categoryName,
        categoryUrl: res.categoryUrl,
        parentCategoryId: res.parentCategoryId ?? null
      });
    })
  }

  updateCategory(): void {
    const formData = this.categoryForm.value;

    const categoryData = {
      categoryName: formData.categoryName,
      categoryUrl: formData.categoryUrl,
      parentCategoryId: formData.parentCategoryId
    };

    this.adminCategoryService.updateCategory(this.categoryId, categoryData).subscribe(() => {
      this.snackbar.open("Category has been updated!", 'Close', {duration: 3000});
    }, () => this.snackbar.open("Could not save. Check the name and parent hierarchy.", "Close", {duration: 4000}));
  }

}
