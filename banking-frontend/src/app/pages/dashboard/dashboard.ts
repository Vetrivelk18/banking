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
  mobileNo = '';
  dob = '';

  showToast = false;
  toastMessage = '';

  constructor(private http: HttpClient) {}

  openCreatePopup() {
    this.showCreatePopup = true;
  }

  closePopup() {
    this.showCreatePopup = false;
  }

  comingSoon(feature: string) {

    this.toastMessage = `${feature} feature coming soon`;

    this.showToast = true;

    setTimeout(() => {
      this.showToast = false;
    }, 2500);

  }

  createAccount() {

    const token = localStorage.getItem('token');

    const payload = {
      holderName: this.holderName,
      mobileNo: this.mobileNo,
      dob: this.dob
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

        console.log("Success:", res);

        this.toastMessage = "✅ Account created successfully";
        this.showToast = true;

        this.showCreatePopup = false;

        // Clear form
        this.holderName = '';
        this.mobileNo = '';
        this.dob = '';

        setTimeout(() => {
          this.showToast = false;
        }, 3000);

      },

      error: (err: any) => {

        console.error("Create Account Error:", err);

        if (err.status === 400 || err.status === 409) {

          // Backend returns JSON
          if (err.error?.error === "Account already exists for this user") {

            this.toastMessage = "⚠️ Account already exists.";

          }
          // Backend returns plain text
          else if (typeof err.error === 'string' &&
                   err.error.includes("Account already exists")) {

            this.toastMessage = "⚠️ Account already exists.";

          }
          else {

            this.toastMessage = "❌ Failed to create account.";

          }

        } else {

          this.toastMessage = "❌ Server error.";

        }

        this.showToast = true;

        setTimeout(() => {
          this.showToast = false;
        }, 3000);

      }

    });

  }

}
