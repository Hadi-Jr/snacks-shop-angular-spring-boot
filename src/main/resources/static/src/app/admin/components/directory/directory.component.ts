import {Component,inject} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import {HttpClient} from '@angular/common/http';
import {forkJoin} from 'rxjs';
import {AdminOrderService} from '../../services/admin-order.service';
import {environment} from '../../../../environments/environment';
@Component({selector:'app-directory',templateUrl:'./directory.component.html'})
export class DirectoryComponent {
  expandedId: number | null = null;
  private http=inject(HttpClient);
  private orders=inject(AdminOrderService);
  private url=environment.apiUrl+'/admin/directory/';
  brandsMode=inject(ActivatedRoute).snapshot.data['mode']==='brands';
  private get options(){return {headers:this.orders.createAuthorizationHeader()};}
  brands:string[]=[]; customers:any[]=[]; history:any[]=[];
  previous:string|null=null; name=''; search=''; state=''; message=''; loading=false;
  ngOnInit(){this.load();}
  load(){
    this.loading=true;
    if(this.brandsMode)this.http.get<string[]>(this.url+'brands',this.options).subscribe({next:r=>{this.brands=r;this.loading=false;},error:()=>this.failed()});
    else forkJoin([this.http.get<any[]>(this.url+'customers',this.options),this.orders.getAllOrders()]).subscribe({
      next:([customers,history])=>{this.customers=customers;this.history=history as any[];this.loading=false;},error:()=>this.failed()});
  }
  failed(){this.loading=false;this.message='Could not complete the request. Check the connection, duplicate names or products using this brand.';}
  saved(){this.message='Changes saved.';this.previous=null;this.name='';this.load();}
  save(){this.http.post(this.url+'brands',{previous:this.previous,name:this.name},this.options).subscribe({next:()=>this.saved(),error:()=>this.failed()});}
  remove(name:string){if(confirm('Delete '+name+'?'))this.http.delete(this.url+'brands',{...this.options,params:{name}}).subscribe({next:()=>this.saved(),error:()=>this.failed()});}
  toggle(c:any){if(confirm('Change account access for '+c.username+'?'))this.http.put(this.url+'customers/'+c.id+'/enabled',!c.enabled,this.options).subscribe({next:()=>this.saved(),error:()=>this.failed()});}
  matches(value:string){return value.toLowerCase().includes(this.search.toLowerCase());}
  get filteredBrands(){return this.brands.filter(b=>this.matches(b));}
  get filteredCustomers(){return this.customers.filter(c=>this.matches([c.username,c.fullName,c.email].join(' ')) && (!this.state || (c.enabled?'active':'inactive')===this.state));}
  customerOrders(id:number){return this.history.filter(o=>o.userId===id);}
  spending(id:number){return this.customerOrders(id).reduce((sum,o)=>sum+(o.orderStatus==='Cancelled'?0:o.totalAmount),0);}
}