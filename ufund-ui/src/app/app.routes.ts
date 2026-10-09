import { Routes } from '@angular/router';
import { SignInPage } from './sign-in-page/sign-in-page';
import { UserPage } from './user-page/user-page';

export const routes: Routes = [
    {
        path: 'signin', 
        component: SignInPage,
        
    },

    {
        path: 'user', 
        component: UserPage,
        
    },

    {
        path: '',
        redirectTo: 'signin',
        pathMatch: 'full'
    }];
