import {ActivatedRoute} from '@angular/router';
import {Component, inject, OnInit} from '@angular/core';
import {AdminOrderService} from "../../services/admin-order.service";

@Component({
  selector: 'app-admin-orders',
  templateUrl: './admin-orders.component.html',
  styleUrls: ['./admin-orders.component.css']
})
export class AdminOrdersComponent implements OnInit{
  expandedId: number | null = null;

  query = inject(ActivatedRoute).snapshot.queryParamMap.get('q') || '';
  status = inject(ActivatedRoute).snapshot.queryParamMap.get('status') || ''; date = ''; message = ''; loading = false;
  get filtered(){return this.orders.filter(o=>(!this.status || o.orderStatus===this.status)
    && (!this.date || new Date(o.orderDate).toLocaleDateString('sv-SE')===this.date)
    && [o.orderId,o.orderNumber,o.name,o.email].join(' ').toLowerCase().includes(this.query.toLowerCase()));}
  transition(order:any,next:string){
    if (!confirm('Mark this order '+next+'?')) return;
    this.adminOrderService.setStatus(order.orderId,next).subscribe({next:()=>{order.orderStatus=next;this.message='Order updated.';},
      error:()=>{this.message='Could not update this order. Refresh and check its current status.';}});
  }
  orders: any[] = [];

  adminOrderService = inject(AdminOrderService);

  ngOnInit() {
    this.getAllOrders();
  }

  getAllOrders() {
    this.loading=true;
    this.adminOrderService.getAllOrders().subscribe((res: any) => {
      this.orders = res; this.loading=false;

    },()=>{this.loading=false;this.message="Could not load orders.";});
  }

}
