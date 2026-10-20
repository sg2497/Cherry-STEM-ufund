import { Routes } from '@angular/router';
import { SignInPage } from './sign-in-page/sign-in-page';
import { UserPage } from './user-page/user-page';
import { ManagerTools } from './manager-tools/manager-tools';
import { HelperTools } from './helper-tools/helper-tools';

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
        path: 'user/manager',
        component: ManagerTools,
    },

    {
        path: 'user/helper',
        component: HelperTools,
    },

    {
        path: '',
        redirectTo: 'signin',
        pathMatch: 'full'
    }];
