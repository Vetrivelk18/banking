import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { CommonModule } from '@angular/common';
import { HttpClient } from '@angular/common/http';


@Component({
  selector: 'app-account-create',
  imports: [FormsModule,CommonModule],
  standalone  : true,
  templateUrl: './account-create.html',
  styleUrl: './account-create.css',
})
export class AccountCreate {

     holderName = '';
     balance = '';

     constructor(private http: HttpClient){}

     response: any;

     createAccount(){
         console.log('Create Account Clicked');
         const payload = {
             holderName:this.holderName,
             balance: this.balance

           };
         this.http.post('http://localhost:8080/api/account/create',
                              payload).subscribe({
                                   next: (res) => {
                                        this.response = res;
                                        alert('Account Created Successfully');
                                      },
                                      error: (err) => {
                                        console.error(err);
                                        alert('Failed to create account');
                                      }
                                });


       }


  }
