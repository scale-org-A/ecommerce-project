import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth-guard';
import { roleGuard } from './core/guards/role-guard';
import { MainLayoutComponent } from './layout/main-layout/main-layout';
import { AdminLayoutComponent } from './layout/admin-layout/admin-layout';
import { CorporateLayoutComponent } from './layout/corporate-layout/corporate-layout';

export const routes: Routes = [
  {
    path: '',
    component: MainLayoutComponent,
    children: [
      {
        path: '',
        loadComponent: () => import('./features/home/home').then(m => m.Home)
      },
      {
        path: 'products',
        loadComponent: () => import('./features/products/product-list/product-list').then(m => m.ProductList)
      },
      {
        path: 'activity',
        canActivate: [authGuard],
        loadComponent: () => import('./features/activity/activity').then(m => m.Activity)
      },
      {
        path: 'products/:id',
        loadComponent: () => import('./features/products/product-detail/product-detail').then(m => m.ProductDetail)
      },
      {
        path: 'shipments',
        canActivate: [authGuard],
        loadComponent: () => import('./features/shipments/shipments').then(m => m.Shipments)
      },
      {
        path: 'checkout',
        canActivate: [authGuard],
        loadComponent: () => import('./features/checkout/checkout').then(m => m.Checkout)
      },
      {
        path: 'cart',
        canActivate: [authGuard],
        loadComponent: () => import('./features/cart/cart').then(m => m.Cart)
      },
      {
        path: 'orders',
        canActivate: [authGuard],
        loadComponent: () => import('./features/orders/order-list/order-list').then(m => m.OrderList)
      },
      {
        path: 'orders/:id',
        canActivate: [authGuard],
        loadComponent: () => import('./features/orders/order-detail/order-detail').then(m => m.OrderDetail)
      },
      {
        path: 'returns',
        canActivate: [authGuard],
        loadComponent: () => import('./features/returns/returns').then(m => m.Returns)
      },
      {
        path: 'profile',
        canActivate: [authGuard],
        loadComponent: () => import('./features/profile/profile').then(m => m.Profile)
      },
      {
        path: 'analytics',
        canActivate: [authGuard],
        loadComponent: () => import('./features/analytics/analytics').then(m => m.Analytics)
      }

    ]
  },
  {
        path: 'ai-assistant',
        canActivate: [authGuard],
        loadComponent: () => import('./features/chat/chat').then(m => m.Chat)
      },
  {
    path: 'auth',
    children: [
      {
        path: 'login',
        loadComponent: () => import('./features/auth/login/login').then(m => m.Login)
      },
      {
        path: 'register',
        loadComponent: () => import('./features/auth/register/register').then(m => m.Register)
      }
    ]
  },
  {
    path: 'corporate',
    component: CorporateLayoutComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['CORPORATE', 'ADMIN'] },
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./features/corporate/dashboard/dashboard').then(m => m.Dashboard)
      },
      {
  path: 'ai-assistant',
  loadComponent: () => import('./features/corporate/ai-assistant/ai-assistant').then(m => m.AiAssistant)
},
      {
        path: 'analytics',
        loadComponent: () => import('./features/corporate/analytics/analytics').then(m => m.Analytics)
      },
      {
        path: 'activity',
        loadComponent: () => import('./features/corporate/activity/activity').then(m => m.Activity)
      },
      {
        path: 'products',
        loadComponent: () => import('./features/corporate/products/products').then(m => m.Products)
      },
      {
        path: 'orders',
        loadComponent: () => import('./features/corporate/orders/orders').then(m => m.Orders)
      },
      {
        path: 'returns',
        loadComponent: () => import('./features/corporate/returns/returns').then(m => m.Returns)
      },
      {
        path: 'customers',
        loadComponent: () => import('./features/corporate/customers/customers').then(m => m.Customers)
      },
    ]
  },
  {
    path: 'admin',
    component: AdminLayoutComponent,
    canActivate: [authGuard, roleGuard],
    data: { roles: ['ADMIN'] },
    children: [
      {
        path: 'dashboard',
        loadComponent: () => import('./features/admin/dashboard/dashboard').then(m => m.Dashboard)
      },

      {
  path: 'ai-assistant',
  loadComponent: () => import('./features/admin/ai-assistant/ai-assistant').then(m => m.AiAssistant)
},
      {
        path: 'audit-log',
        loadComponent: () => import('./features/admin/audit-log/audit-log').then(m => m.AuditLog)
      },
      {
        path: 'users',
        loadComponent: () => import('./features/admin/users/users').then(m => m.Users)
      },
      {
        path: 'stores',
        loadComponent: () => import('./features/admin/stores/stores').then(m => m.Stores)
      },
      {
        path: 'categories',
        loadComponent: () => import('./features/admin/categories/categories').then(m => m.Categories)
      },
      {
        path: 'analytics',
        loadComponent: () => import('./features/admin/analytics/analytics').then(m => m.Analytics)
      },
    ]
  },
  {
    path: '**',
    redirectTo: ''
  }
];
