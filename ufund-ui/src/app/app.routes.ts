import { Routes } from '@angular/router';
import { SignInPage } from './sign-in-page/sign-in-page';
import { UserPage } from './user-page/user-page';
import { ManagerTools } from './manager-tools/manager-tools';
import { HelperTools } from './helper-tools/helper-tools';
import { WelcomePage } from './welcome-page/welcome-page';
import { SignUpPage } from './sign-up-page/sign-up-page';
import { Leaderboard } from './leaderboard/leaderboard';


// Defines all of the routes for the UI
export const routes: Routes = [
    // Route for the sign-in page
    {
        path: 'signin', 
        component: SignInPage,
    },

    // Route for the sign-up page
    {
        path: 'signup', 
        component: SignUpPage,
    },

    // Route for the leaderboard page
    {
        path: 'leaderboard', 
        component: Leaderboard,
    },

    // Route for the user page, which will contain a manager or a helper page
    {
        path: 'user', 
        component: UserPage,  
    },

    // Route for the manager tools page, which will be displayed when a manager is logged in
    {
        path: 'user/manager',
        component: ManagerTools,
    },


    // Route for the helper tools page, which will be displayed when a helper is logged in
    {
        path: 'user/helper',
        component: HelperTools,
    },


    // Route for the welcome tools page, which will be displayed when a user opens the page
    {
        path: 'CherrySTEM',
        component: WelcomePage
        ,
    },

    // Default route, to be redirected to the sign in page
    {
        path: '',
        redirectTo: 'CherrySTEM',
        pathMatch: 'full'
    }];
