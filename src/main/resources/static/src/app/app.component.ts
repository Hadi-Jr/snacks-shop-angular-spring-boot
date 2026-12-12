import { Component } from '@angular/core';
import {UserStorageService} from "./storage/user-storage.service";

@Component({
  selector: 'app-root',
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  title = 'yoursnacks';
  protected readonly UserStorageService = UserStorageService;
}
