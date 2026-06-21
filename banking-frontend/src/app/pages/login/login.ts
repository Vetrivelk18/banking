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

  email = '';
  password = '';

  loading = false;
  errorMsg = '';

  showRegisterPopup = false;

  // REGISTER FIELDS
  regName = '';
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

    this.authService.login(payload).subscribe({
      next: (res: any) => {

        this.loading = false;

        // JWT STORE (IMPORTANT PART)
        localStorage.setItem('token', res.token);

        console.log('JWT TOKEN:', res.token);

        this.router.navigate(['/dashboard']);
      },

      error: () => {
        this.loading = false;
        this.errorMsg = 'Invalid credentials';
      }
    });
  }

  // ---------------- REGISTER POPUP ----------------
  openRegister() {
    this.showRegisterPopup = true;
  }

  closeRegister() {
    this.showRegisterPopup = false;
  }

  register() {

    const payload = {
      //name: this.regName,
      email: this.regEmail,
      password: this.regPassword
    };

    this.authService.register(payload).subscribe({
      next: () => {
        alert('Registration successful');
        this.closeRegister();
      },
      error: () => {
        alert('Registration failed');
      }
    });
  }
}
