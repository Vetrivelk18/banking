import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard {

  showCreatePopup = false;

  holderName = '';
  balance: number = 0;

  showToast = false;
  toastMessage = '';

  constructor(private http: HttpClient) {}

  openCreatePopup() {
    this.showCreatePopup = true;
  }

  closePopup() {
    this.showCreatePopup = false;
  }

  createAccount() {

    const token = localStorage.getItem('token');

    console.log('TOKEN = ', token);

    const payload = {
      holderName: this.holderName,
      balance: this.balance
    };

    this.http.post(
      'http://localhost:8080/api/account/create',
      payload,
      {
        headers: {
          Authorization: `Bearer ${token}`
        }
      }
    ).subscribe({

      next: (res: any) => {

        console.log('SUCCESS', res);

        this.toastMessage = '✅ Account Created Successfully';
        this.showToast = true;

        this.holderName = '';
        this.balance = 0;

        this.showCreatePopup = false;

        setTimeout(() => {
          this.showToast = false;
        }, 3000);
      },

      error: (err: any) => {

        console.error('ERROR', err);

        this.toastMessage = '❌ Failed To Create Account';
        this.showToast = true;

        setTimeout(() => {
          this.showToast = false;
        }, 3000);
      }
    });
  }
}
