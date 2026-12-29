import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

@Component({
  selector: 'app-home',
  standalone: true,
  imports: [RouterLink],
  templateUrl: './home.html',
  styleUrl: './home.css'
})
export class Home {
  features = [
    { emoji: '📦', title: 'Wide Product Range', desc: 'Thousands of products from verified stores' },
    { emoji: '🚚', title: 'Fast Delivery', desc: 'Track your orders in real-time' },
    { emoji: '↩️', title: 'Easy Returns', desc: 'Hassle-free return process' },
  ];

  categories = [
  { name: 'Electronics', emoji: '📱', id: 1 },
  { name: 'Clothing', emoji: '👕', id: 2 },
  { name: 'Home & Garden', emoji: '🏠', id: 3 },
  { name: 'Sports', emoji: '⚽', id: 4 },
  { name: 'Books', emoji: '📚', id: 5 },
  { name: 'Beauty', emoji: '💄', id: 6 },
  { name: 'Toys', emoji: '🧸', id: 7 },
  { name: 'Food', emoji: '🍎', id: 8 },
  { name: 'Automotive', emoji: '🚗', id: 9 },
  { name: 'Other', emoji: '📦', id: 10 },
];
}
