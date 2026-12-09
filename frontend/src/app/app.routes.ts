import { TrailReportComponent } from './pages/trail-report/trail-report.component';
import { RemindersComponent } from './pages/reminders/reminders.component';
import { ProfileComponent } from './pages/profile/profile.component';
import { AdminComponent } from './pages/admin/admin.component';
import { RegisterComponent } from './pages/register/register.component';
import { Routes } from '@angular/router';
import { HikeListComponent } from './pages/hike-list/hike-list.component';
import { CreateHikeComponent } from './pages/create-hike/create-hike.component';
import { LoginComponent } from './pages/login/login.component';

export const routes: Routes = [
  { path: 'admin/reports', component: TrailReportComponent },
  { path: 'admin/reminders', component: RemindersComponent },
  { path: 'profile', component: ProfileComponent },
  { path: 'admin/hikers', component: AdminComponent },
  { path: 'register', component: RegisterComponent },
  {
    path: '',
    redirectTo: 'hikes',
    pathMatch: 'full'
  },
  {
    path: 'hikes',
    component: HikeListComponent
  },
  {
    path: 'organizer/create-hike',
    component: CreateHikeComponent
  },
  {
    path: 'login',
    component: LoginComponent
  }
];




