import {Injectable, inject} from '@angular/core';
import {Subject, startWith, switchMap, catchError, of, map, shareReplay} from 'rxjs';
import {CustomerCartService} from '../../customer/services/customer-cart.service';
import {GuestCartService} from '../../guest/services/guest-cart.service';
import {UserStorageService} from '../../storage/user-storage.service';
@Injectable({providedIn:'root'})
export class CartBadgeService {
  private guest = inject(GuestCartService);
  private customer = inject(CustomerCartService);
  private changes = new Subject<void>();
  count = this.changes.pipe(startWith(undefined),switchMap(() => {
    const id = UserStorageService.getUserId();
    return (id ? this.customer.getUserCart(id) : this.guest.getGuestCart()).pipe(
      map((cart:any) => cart.cartItems.reduce((sum:number,line:any)=>sum+line.orderVolume,0)),catchError(()=>of(0)));
  }),shareReplay({bufferSize:1,refCount:true}));
  refresh(){this.changes.next();}
}