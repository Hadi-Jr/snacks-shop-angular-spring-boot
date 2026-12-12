import {Component, inject, OnInit} from '@angular/core';
import {AdminOrderService, Dashboard} from '../../services/admin-order.service';

@Component({
  selector: 'app-dashboard',
  templateUrl: './dashboard.component.html',
  styleUrls: ['./dashboard.component.css']
})
export class DashboardComponent implements OnInit {
  private orders = inject(AdminOrderService);
  data?: Dashboard;
  maximum = 1;
  failed = false;

  ngOnInit() { this.load(); }

  load() {
    this.failed = false;
    this.orders.getDashboard().subscribe({
      next: data => {
        this.maximum = Math.max(1, ...data.months.map(row => row.revenue));
        this.data = data;
      },
      error: () => this.failed = true
    });
  }
}
