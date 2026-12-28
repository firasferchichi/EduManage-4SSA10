import { Component, OnInit } from '@angular/core';
import { ShellComponent } from './layout/shell.component';
import { AuthService } from './core/auth.service';

@Component({
  selector: 'app-root',
  imports: [ShellComponent],
  template: `<app-shell />`,
})
export class AppComponent implements OnInit {
  constructor(private auth: AuthService) {}
  ngOnInit(): void {
    this.auth.loadMe().subscribe();
  }
}
