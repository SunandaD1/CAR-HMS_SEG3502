import { Routes } from '@angular/router';
import { HikeListComponent } from './pages/hike-list/hike-list.component';

export const routes: Routes = [
  {
    path: '',
    redirectTo: 'hikes',
    pathMatch: 'full'
  },
  {
    path: 'hikes',
    component: HikeListComponent
  }
];