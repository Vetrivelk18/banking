import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [FormsModule, CommonModule],
  templateUrl: './login.html',
  styleUrl: './login.css'
})
export class Login {

  // LOGIN
  email = '';
  password = '';

  loading = false;
  errorMsg = '';

  // REGISTER POPUP
  showRegisterPopup = false;

  // REGISTER FIELDS
  regEmail = '';
  regPassword = '';

  constructor(
    private authService: AuthService,
    private router: Router
  ) {}

  // ---------------- LOGIN ----------------

  login() {

    if (!this.email || !this.password) {
      this.errorMsg = 'Email and password required';
      return;
    }

    this.loading = true;
    this.errorMsg = '';

    const payload = {
      email: this.email,
      password: this.password
    };

    console.log("Login Payload:", payload);

    this.authService.login(payload).subscribe({

      next: (res: any) => {

        this.loading = false;

        localStorage.setItem('token', res.token);

        console.log("JWT:", res.token);

        this.router.navigate(['/dashboard']);
      },

      error: (err) => {

        this.loading = false;

        console.error(err);

        this.errorMsg = 'Invalid credentials';
      }

    });

  }

  // ---------------- REGISTER ----------------

  openRegister() {
    this.showRegisterPopup = true;
  }

  closeRegister() {
    this.showRegisterPopup = false;
  }

  register() {

    if (!this.regEmail || !this.regPassword) {
      alert("Email and Password are required");
      return;
    }

    const payload = {
      email: this.regEmail,
      password: this.regPassword
    };

    console.log("Register Payload:", payload);

    this.authService.register(payload).subscribe({

      next: () => {

        alert("Registration successful");

        this.regEmail = '';
        this.regPassword = '';

        this.closeRegister();

      },

      error: (err) => {

         console.error(err);

         console.log("Status:", err.status);
         console.log("Response:", err.error);

         alert(err.error);


      }

    });

  }

}
