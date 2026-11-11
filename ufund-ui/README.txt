This is the directory for your UI code. 
Update this file as you see fit and be sure to document and maintain as you go.

=================================V.1=================================

The UI for the ufund uses two 'pages', the sign in page and the user page. When the initial 
request for the ufund page is made, the UI redirects to the sign in page, this redirect can
be seen in the app.routes.ts file. Assuming the user inputs some value for the username, the UI
will send the user to the userpage. The contents of this page change depending on the username that 
was given. For any case, the needs in the cupboard are displayed. If the username given was 'admin' the 
userpage will contain the needs cupboard, and the page 'manager-tools'. If any other username was given, the 
userpage will still contain the same needs cupboard, but the page 'helper-tools' will be shown instead of 
'manager-tools'. 

UserPage - Manager Version
    When a manager signs in the user page will display the 'manager-tools' page along with a version of the 
    cupboard unique to the manager role. The needs in the cupboard each will have buttons to edit and delete.
    These functionalities are handled by the 'cupboard.service.ts' file, which manages all of the manager
    actions. The small 'manager-tools' page will show input boxes to add a need, which is also handled by 
    the cupboard service. 

UserPage - Helper Version
    When a helper signs in the user page will display the 'helper-tools' page along with a version of the 
    cupboard unique to not only the manager role but also the specific user currently signed in. Instead of 
    buttons to edit the needs, each need in the cupboard will have an input box and a button to 'Add to Basket'
    which will add the need to the current users funding basket. The small 'helper-tools' page will show the 
    all of the elements currently in the users funding basket, and show the current total along with a checkout 
    button. These functionalities are handled by the 'basket.service.ts' file, which manages all of the helper 
    actions.

=================================V.2=================================

The new UI has 5 pages, a welcome page, leaderboard page, signin page, signup page, and the cupboard view 
of the current signed in user. The cupboard pages are the same as the previous implementation functality wise. 
The sign in, sign up, and leaderboard pages were made for enhancement implementation. The biggest difference 
between the sign in and sign up pages is the sign up page creates a new user, and the sign in logs into a user 
account. Both on completion route to the respective users cupboard view, and further implementation notes can be 
seen in api files. The leaderboard keeps a record of all of the contributions that were non-anonymous and ranks them 
by countribution amount. The navigation bar also now includes the a banner that shows the top contributer along with 
their current contribution amount. Both the leaderboard and the banner use the user service to send request for 
the ranked contributor list. More in depth explainations of each page can be seen in their respective folders within the UI.

Resources:
- https://angular.love/tap-rxjs-reference
- https://angular.dev/guide/templates/pipes
- https://www.delftstack.com/howto/angular/session-storage-in-angular/ 
- https://angular.dev/api/common/http/withInterceptors
- https://developer.mozilla.org/en-US/docs/Web/JavaScript/Reference/Global_Objects/encodeURIComponent 
- https://angularindepth.com/article/angular-signals-complete-guide/ 
- https://angular.dev/guide/http/setup
- https://angular.dev/guide/templates/control-flow 
- https://angular.dev/guide/routing/navigate-to-routes 
- https://blog.angular-university.io/angular-jwt-authentication/
- https://v17.angular.io/api/core/computed

