import {Component, inject, HostListener} from '@angular/core';
import {forkJoin} from 'rxjs';
import {Router} from '@angular/router';
import {GeneralCategoriesService} from '../../services/general-categories.service';
interface Category {categoryId:number; categoryName:string; parentCategoryId:number|null}
@Component({selector:'app-sec-tootbar', templateUrl:'./sec-toolbar.component.html', styleUrls:['./sec-toolbar.component.css']})
export class SecToolbarComponent {
  private service=inject(GeneralCategoriesService);
  router=inject(Router);
  categories:Category[]=[];
  path:Category[]=[];
  open=false;
  failed=false;
  ngOnInit(){ this.load(); }
  load(){
    this.failed=false;
    forkJoin([this.service.getMainCategories(),this.service.getSubCategories()]).subscribe({
      next:([main,sub])=>this.categories=[...(main as Category[]),...(sub as Category[])],
      error:()=>this.failed=true});
  }
  children(parent:number|null){return this.categories.filter(c=>c.parentCategoryId===parent);}
  get columns(){return [this.children(null),...this.path.map(c=>this.children(c.categoryId)).filter(list=>list.length)];}
  expand(category:Category,level:number){this.path=[...this.path.slice(0,level),category];}
  close(){this.open=false;this.path=[];}
  @HostListener('document:keydown.escape') escape(){this.close();}
  get options(){
    const rows:{id:number,label:string}[]=[];
    const visit=(parent:number|null,depth:number)=>this.children(parent).forEach(c=>{
      rows.push({id:c.categoryId,label:'— '.repeat(depth)+c.categoryName});visit(c.categoryId,depth+1);
    });
    visit(null,0);return rows;
  }
  columnIndex(index:number){return index;}
  leave(box:HTMLElement){if(!box.contains(document.activeElement))this.close();}
  enterBranch(event:Event,category:Category,level:number,box:HTMLElement){
    if (!this.children(category.categoryId).length)return;
    event.preventDefault();
    this.expand(category,level);
    setTimeout(()=>box.querySelectorAll('.column')[level+1]?.querySelector('a')?.focus());
  }
}
