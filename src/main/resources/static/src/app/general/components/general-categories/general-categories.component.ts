import {Component, inject, OnInit} from '@angular/core';
import {GeneralCategoriesService} from "../../services/general-categories.service";
import {ActivatedRoute, Router} from "@angular/router";

@Component({
  selector: 'app-general-categories',
  templateUrl: './general-categories.component.html',
  styleUrls: ['./general-categories.component.css']
})
export class GeneralCategoriesComponent implements OnInit{

  generalCategoryService = inject(GeneralCategoriesService);

  activatedRoute = inject(ActivatedRoute);

  mainCategories: any[] = [];
  subCategories: any[] = [];

  selectedCategoryId: number | null = null;

  ngOnInit() {
    this.getMainCategories();
    this.getSubCategories();

    this.activatedRoute.paramMap.subscribe(params => {
      const categoryId = params.get('categoryId');
      if (categoryId) {
        this.selectedCategoryId = +categoryId;
      } else {
        this.selectedCategoryId = null;
      }
    });
  }

  getMainCategories() {
    this.generalCategoryService.getMainCategories().subscribe((res: any) => {
      this.mainCategories = res;
    });
  }

  getSubCategories() {
    this.generalCategoryService.getSubCategories().subscribe((res: any) => {
      this.subCategories = res;
    });
  }

  get categoryName(){return [...this.mainCategories,...this.subCategories].find(c=>c.categoryId===this.selectedCategoryId)?.categoryName || 'Browse snacks';}
}
