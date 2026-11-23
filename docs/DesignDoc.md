---
geometry: margin=1in
---
# PROJECT Design Documentation
<<<<<<< HEAD

=======
>>>>>>> 19310faaafa0a6121dfc6f3327ce0132de2b447b
## Team Information
* Team name: CherrySTEM
* Team members
  * NATHAN
  * SHAURYA
  * IZZY
  * ODIN
  * CAMERON

## Executive Summary

This is a summary of the project.

### Purpose

This application is a ufund platform focused on funding STEM education for students. The general requirements for the 
ufund are that there is 2 kinds of users, a manager and a helper. Both roles must be able to view a needs cupboard, 
but they both can interact with it differently. A manager can create needs for the cupboard, edit needs that are in
the cupboard, and delete needs in the cupboard. A helper can see the needs that have been created by the manager
and select needs to add to their cart. After finalizing items in thier cart, a helper can choose to checkout and fund 
all the needs they have choosen. This application allows for a surplus of needs to be donated, allowing helpers to fund 
more than the quantity required. In the context of this application two enhancements were added, full authenication and 
a leaderboard. The leaderboard lists all of the users and orders them by how much they have contributed to the ufund. With
full authenication, helpers can sign up and sign in with a username and password that are encrypted. When signing up users 
give their email and choose a secret question, so that if they need to change thier password or forget, they can reset it. 


### Glossary and Acronyms
| Term | Definition |
|------|------------|
| SPA | Single Page |
| SMTP | Simple Mail Transfer Protocal |
| HTTP | HyperText Transfer Protocal |
| CSRF | Cross Site Request Forgery |


## Requirements

This section describes the features of the application.

<<<<<<< HEAD

=======
>>>>>>> 19310faaafa0a6121dfc6f3327ce0132de2b447b
### Definition of MVP

* Managers ~
  * Must be able to see all the needs in the cupboard
  * Must be able to sign in with 'admin' username
  * Must be able to edit needs in the cupboard
  * Must be able to add needs to the cupboard
  * Must be able to delete needs in the cupboard
* Helpers ~
  * Must be able to see all the needs in the cupboard
  * Must be able to sign in with any other username
  * Must be able to add needs to their funding basket
  * Must be able to remove needs from their funding basket
* Users ~
  * Must be able to see a leaderboard with the top donor 
  * Must be able to sign up if they don't have an account
  * Must be able to sign in if they have an account

### MVP Features

* Managers ~
  * As a manager I want to see all the needs in the cupboard so I know the current state of the cupboard.
  * As a manager I want to edit needs in the cupboard so I can give helpers the most accurate information about a need.
  * As a manager I want to add needs to the cupboard so that I can let helpers know what my ufund needs. 
  * As a manager I want to delete needs to the cupboard so that helpers don't fund a need that I no longer need.  
* Helpers ~
  * As a helper I want to see all the needs in the cupboard so I can decide what to fund.
  * As a helper I want to add needs to my funding basket so that I can contribute to the ufund.
  * As a helper I want to remove needs from my funding basket so I don't have to contribute as much if I change my mind.
  * As a helper I want to sign up so that I can contribute to the ufund.
* Users ~
  * As a user I want to sign in so that I can manipulate needs according to my role. 
  * As a user I want to sign out so that I someone else can sign into the ufund.
  * As a user I want to be able to see a leaderboard so that I know who the top donor is.
  * As a user I want to open the application to a home page so that I know what the ufunds goal is. 



### Enhancements
We implemented a leader board and full authentication

* Leaderboard
  * When helpers fund needs their total can be added to a leaderboard
  * Whoevers total accross all contributions they have made is the highest will have thier name displayed on a banner on every page
  * A leaderboard page shows all of the total contributions made and ranks them from highest to lowest  

* Full Authentication
  * Helpers sign up with a username, email, password (of at least 12 characters), and a security question and answer, and must confirm their email before signing in
  * The admin account is the only manager and its password is set manually on the backend
  * Signing in creates a session stored in a secure cookie, which ends after 30 minutes of inactivity or 8 hours of on and off activity
  * Only managers can create, edit, and delete needs, and only helpers can use the funding basket and checkout
  * Users who forget their password get a reset link by email that lasts 30 minutes and requires their secret question answer, with only 5 allowed attempts at password reset.
  * Passwords and answers are hashed with BCrypt, tokens are stored as SHA-256 hashes, and CSRF protection is enabled for the frontend.

## Application Domain

This section describes the application domain.

![Domain Model](domain-model.png)

This application has 3 main entities, a funding basket, a cupboard, and users. The funding basket and the cupboard contain need entities. There are 2 different types of users, a manager and a helper. A helper can see the needs in the cupboard, but cannot edit them. A helper can edit a funding basket, and can add needs from the cupboard to the funding basket. A manager manages the needs cupboard, and can edit the needs within it. 

## Architecture and Design

This section describes the application architecture.

### Summary

The following Tiers/Layers diagram shows a high-level view of the webapp's architecture. 

![The Tiers & Layers of the Architecture](architecture-tiers-and-layers.png)

The web application is built using the **Presentation**(frontend), **Application**(backend), **Data** tiered architecture. 

The Presentation (frontend) is a client‑side SPA built with Angular, using HTML, CSS, and TypeScript to deliver the user interface and handle all user interactions.

The Application (backend) tier exposes RESTful APIs, implements business logic, and uses repositories/DAOs to interact with the underlying Data tier for persistence.

The Data contains the mechanisms responsible for storing, retrieving, and managing the application’s data using low‑level storage systems.

Both the Application and Data tiers are implemented using Java and the Spring Framework, with details of their internal components provided below.


### Overview of User Interface

This section describes the web interface and flow; this is how the user views and interacts with the web application.

The main page of the UFund will be the cupboard. This will allow for user to find the needs in the cupboard. Each will display the name cost, quantity, and then type.You can search for needs as well. At the top there will be other pages to navigate to including the personal funding basket.
![UI First Concept Layout](<UI Screenshots\CSMockHelper.png>)

### 
The initial design had 2 pages, a signin page and a user page. The user page had two versions, a manager and helper version. 
These are the initial mockups.
* Manager Page: 
![Manager Layout](<UI Screenshots\CSMockManager.png>)

* Helper Page: 
![Helper Layout](<UI Screenshots\CSMockHelper.png>)

* SignIn Page: 
![SignIn Layout](<UI Screenshots\CSMockSignIn.png>)

The final interface has 5 main components a welcome page, leaderboard page, signin page, signup page, and the cupboard view 
of the current signed in user. The welcome page shows a short overview of the purpose of our ufund. The signup and signin pages 
allow for user input for creating or accessing accounts. The leaderboard is a page to store all of the contributions made by 
helpers in decending order. Finally the cupboard view is two seperate components, the user-page and either a helper-tools page or a 
manager-tools page. When a user signs in they are directed to a user page and depending on thier role a small portion on the right 
of the screen page shows thier respective tool set. For a manager this means an read to create needs. For a helpler this means thier funding basket and a message section to see any updates to needs that have happened. The signin and sign up pages have seperate components for thier query sections, this was used to divide the complexity of the front end and try to keep everything as organized as possible. 
These are the final designs that were implemented.
* Home Page: 
![Home Page](<UI Screenshots\CSHome.png>)

* SignIn Page: 
![SignIn page](<UI Screenshots\CSSignIn.png>)

* SignUp Page: 
![SignUp Page](<UI Screenshots\CSSignUp.png>)

* Helper Page: 
![Helper Page](<UI Screenshots\CSHelper.png>)

* Manager Page: 
![Manager Page](<UI Screenshots\CSManager.png>)

* Leaderboard Page: 
![LeaderBoard Page](<UI Screenshots\CSLeaderboard.png>)


Based on feedback and our own relfection on the UI, some improvements we might make given more time would be adding some more
to the home page visually, and making the alerts that show up in the messages tab a bit more visual.
### Presentation Tier
The UI starts on the welcome page, which includes a navigation bar that allows to navigate to either a leaderboard, the signin, or signup pages. The leaderboard page displays just the list total contributions made my each user, listed from highest to lowest. The signup and signin pages allow for the user to create or access their account. Once signed in, the user can see a cupboard button on the nav bar and their username along with a logout button. The users cupboard page will have the needs cupboard and either their funding basket or a place to add needs depending on thier role. If the user is a helper, they will see a list of all the needs they plan to contribute to and the total that they are planning to contribute. Their view of the cupboard will have an input box to input an amount of a need to add to their basket, and a button to add that quantity. If the user is a manager, they will see several queries for information about a need so they can add needs to the cupboard, and their view of the needs in the cupboard will have a delete and edit button so they can manipulate needs they have already created. 

* Sequence diagram for adding a need to the cart
<<<<<<< HEAD
![Replace with leaderboard page image](adding-to-cart.png)
=======
![LeaderBoard Image](adding-to-cart.png)
>>>>>>> 19310faaafa0a6121dfc6f3327ce0132de2b447b

### Application Tier
> 
The application tier handles all of the logic. In terms of our project it handles all of the request for authentication, funding 
baskets, the needs cupboard, and the leaderboard. This tier communicated between the front end and where the data is actually stored.    
#### API Layer

  The API layer is what is reponsible for receiving HTTP requests from the client and then processing those requests. The client connects to the service layer in order to work with the data in the application. The API layer validates requests to ensure only valid requests are passed to the service layer. The main class supporting this layer is NeedController.java which is what handles the requests that are HTTP that involves Need objects. It takes requests to create, retreive, update, and delete which interact with needs and then passes it onto the NeedService.java class before then return the HTTP response. It returns 200 OK if the interaction with the Need was successful, 404 NOT_FOUND if the Need could not be found/doesn't exist, or it returns a 400 BAD_REQUEST if the information that it was provided isnt valid


* NeedController - This class is responsible for processing requests relating to Needs and returning a HTTP status
* UserController - This class is responsible for processing requests relating to Users and returning a HTTP status
* AuthController - This class is responsible for processing requests relating to non logged in users and returning a HTTP status
* LogIntercepter - This class is responsible for capturing and logging incoming and outgoing HTTP requests

![API Layer Diagram](api-layer.png)

#### Business Layer
* The business layer is using layered structure.
* Controller layer — NeedController.java handles incoming HTTP requests such as GET, POST, PUT, and DELETE. It validates handles API requests and data input, it is the link between the front end and the backend.
* Service layer — NeedService.java, userService.java and BasketService.java contains the business logic. They communicate between the controller and repository, it contains handlers that guide actions in the repository before reutrning or storing needs.
* Repository layer — NeedRepository.java is an interface contains methods for data access, NeedFileRepository.java implements them using file storage. This layer is creates, retrives and updates the data.
* Entity layer — Need.java represents the core data structure of the model, it contaisn the need class and its methods. It defines properties like name,cost,type.
* Interceptor layer — LogInterceptor.java handles behavior such as logging HTTP requests without placing that logic directly inside the controllers.
* UfundApiApplication.java starts the Spring Boot application andWebConfig.java configures web based behavior such as registering interceptors.

* BasketService - This class is responsible for the business logic of the funding basket entity.
* NeedService - This class is responsible for the business logic of the need entity.
* UserService - This class is responsible for the business logic of the user entity.
* AccountService - This class is responsible for the buisness logic of AccountToken entities and creating users.
* EmailService - This class is responsible for the buisness logic of sending emails to users.
* AlertService - This class is responsible for the business logic that creates alerts for needs as well as returns them to the user.
* SessionService - This class is responsible for the buisness logic of the session entity
* ContributionService - This class is responsible for the buisness logic of the contribution entity
* FundingBasket - This class is an entity that contains needs for the user's with a role of helper to access.
* Need - This class is an entity that contains information of a need that users can access and manipulate through the ui.
* User - This class is an entity that represents the user of the application who is either a helper or manager.
* AccountToken - This class is an entity that represents an account token for verification and recovery.
* Session - This class is an entity that represents a current session stored locally.
* Contribution - This class is an entity that represents a contribution made by a user.


![Replace with your Business Layer class diagram 1, etc.](business-layer-placeholder.png)

#### Persistence Layer
This layer is what manages how the data is stored in the application, and how it is updated and retrived. It is what seperates the data and business logic. The repository interfaces allow for the application to access data without it being able to directly access the implementation. The file repositories then are responsible for reading and writing the information onto the JSON files in the data layer for users, needs, contributions, account tokens, and sessions. This allows for the application to be well maintained and allows for future implementations without having to change everything else within the application.

* AccountTokenFileRepository - This class is responsible for fetching and handling data in the JSON for AccountTokens
* ContributionRepository - This interface allows for Open/Closed principle and it disallows directly accessing the ContributionFileRepository
* ContributionFileRepository - This class is responsible for fetching and handling data in the JSON for Contributions
* JsonListFile - This class represents a JSON file containing a list of items for handling tokens and sessions
* NeedRepository - This interface allows for Open/Closed principle and it disallows directly accessing the NeedFileRepository
* NeedFileRepository - This class is responsible for fetching and handling data in the JSON for Needs
* Repository - This interface makes it so no changes are necessary in the future and other Repository types can implement it
* SessionFileRepository - This class is responsible for fetching and handling data in the JSON for Sessions
* UserFileRespository - This class is responsible for fetching and handling data in the JSON for Users
* UserRepository - This interface allows for Open/Closed principle and it disallows directly accessing the UserFileRepository


![Replace with your Persistence Layer class diagram 1, etc.](persistence-layer.png)

### Data Tier

The data tier of our architecture stores all of the information that needs to be recorded in the application. These pieces of data include the needs in the cupboard, the users that have records in the application, the contributions each user has made, and the tokens for each account (used for full authentication).

## OO Design Principles
* Law of Demeter:
  Every class in a layer only communicates with the necessary classes in the layer directly below or adjacent to said class.
  Within the api layer, as shown in the api layer diagram, every controller only accesses the services directly related to said controller. NeedController only needs to accsess NeedService of the buisness layer and thus only talks to that.
  Within the buisness layer, as shown in the buisness layer diagram, each service uses only its related entities. These services do at times need to interact with each other to recieve information, this notably prevents unnecessary overlapping in communication. For instance, NeedService interacts with the Need entity as well as the AlertService and ContributionService.
  This principle of design has been crutial during the entire development. The only hiccup which came in integrating the law of demeter so deeply was figuring out how to have a basket which communicated with both needs and users. 
* Dependency Inversion:
  Abstractions should be used to make the product more flexible.
  Every repository uses interfaces stemming from a genaric parent Repository interface. From there interfaces are used to specify what the Repository holds and complete the generic. It is only after this that FileRepository classes were written to implement these interfaces for interaction with Json files. This flexibility allows for different formats of repositories/databases to be used.
  The User entity does not use dependency inversion as it was decided it was simpler to have an enum variable that determined if one was a helper or manager.
* Open/Closed Principles
  All classes and methods should be closed for modification but open to extension.
  Through the work done for dependency inversion the Repository interfaces and classes are open to a wide range of extension through implementing the interfaces. This also means no modification for the parent interfaces are required.
* Low Coupling:
  Minimal coupling exists across all classes.
  No class relies on the internal logic of any other class. When interfaces are not used it is because the result of methods remain the same despite the internal logic. The NeedController uses the NeedService which then uses a NeedRepository. NeedController is not aware of NeedRepository. This allows for bugs to be identified really easily.
  When interfaces are used, the master interface is always what is referenced. The Repository interfaces are always referenced over the FileRepository classes.

![API Layer](api-layer.png)
![Buisness Layer](business-layer-placeholder.png)

## Static Code Analysis/Future Design Improvements

* Null Output Prevention on Lookup
Our first fault is how the backend handles lookups. When we search for a need or a user, we get back an Optional. In several places, like NeedService's delete and fund methods, we call .get() without checking first if the Optional is empty. Four instances of this were flagged as bugs. If the item isn't there, the request crashes with a 500 Server Error instead of a 404 Not Found Error.

![NeedService Vulnerabilities](StaticCodeScreenshots/1-1.png)
![AccountService Vulnerabilities](StaticCodeScreenshots/1-2.png)

To fix it, we would look each item up once, store the result, and handle the empty case on purpose using an orElse. In UserService, we'd also move the null check on a user's role so it runs before we use the role. With these implementations, a clear error message will be returned when data that doesn't exist is attempted to be retrieved.

* Synchronous Lock on Shared Data on Simultaneous Requests
Our second fault is about what happens when two requests hit the server at the same time. Our repositories store data in plain HashMaps and save them to JSON files, but two different services can modify those maps while having two different locks. That means two saves can collide and corrupt a file if they occur at the exactly the same time, constituting a race condition.

![NeedController Vulnerabilities](StaticCodeScreenshots/2-1.png)
![AlertTable Vulnerabilities](StaticCodeScreenshots/2-2.png)
![ContributionFileRepository Vulnerabilities](StaticCodeScreenshots/2-3.png)

To fix this, we'd synchronize every repository method similar to how SessionFileRepository is synchronized. We would first write to a temporary file and then swap it into place after the action is complete. The checkout process would also be synchronized. Finally, the static alert ID counter would be changed to a per-instance counter. In addition, it would be in best practice to log all failures instead of doing nothing with them.

* BasketService Features Lack Finish
Our third fault is that the funding basket is missing implementation that connects it entirely to our overching system. To begin, BasketService injects an AlertService it never uses, and it reads a quantity variable in getBasket that it never does anything with. These are leftovers from features that were never fully implemented.

![BasketService Vulnerabilities](StaticCodeScreenshots/3-1.png)

When a helper adds a need, we increase its subscriber count, but we never save that change, and we never decrease it when an item is removed. Since alerts only clear once every subscriber has seen them, a wrong count can lead to some alerts never clearing.

To fix the fault, we would move the subscriber count updates into NeedService, save them, and then lower the count on removal and checkout.

## Future Design Improvements

* Embedded Database
When it comes to future design imporvements we would implement we think a large change that would enhance the quality of our product is an embedded database using SQLite. With a more robust database we would not need to worry about managing multiple JSON files at once and worry about what data is being saved, as all data would be going into and out of the same place. 

* Seperating Users and Their Baskets
Another Design change that would improve the user experience and increase error prevention is seperating a User and their basket entity. Since both currently live in the same place it makes it required for an outside entity to keep track of the original price and quantity, instead of the basket itself. By seperating users and their baskets alerts would be found on loadup of the basket, not preemptively and then stored in memory. 

* Correctly Representing a Cost Value
For a quick architecture fix with minor implementation changes we would alter the data value of a need's cost from a double to a long, as this would allow for proper monetary values that are not prone to rounding errors. While a minor fix, it would improve the overall functionality of the application and prevent errors.

## Testing

### Acceptance Testing

We have 12 user stories in sprint 2 and 12 user stories in sprint 3 and all of them passed all of their acceptance criteria tests. Our user stories were across 4 epics in sprint 2 with 22 acceptance criteria. Sprint 3 saw 20 acceptance criteria which all passed. Many issues were faced during acceptance testing which included inter dependency of many stories, changes in proposed architecture causing merge conflicts and needs during development, incomplete unit tests. If we decided during development to change our product requirements during development phase, we made changes our stories and acceptance criteria in the acceptance test plan accordingly.


### Unit Testing and Code Coverage

![Code Coverage Report Overview](CoverageScreenshots/CodeCoverageSprint4.png) 

We achieved 90% code coverage, which hits our goal. Our unit testing strategy entialed analyzing each method within each class, and seeing where response could differ based on the content and quality of given parameters. The largest gap was in our service layer in the AccountService class. The sheer size of the class and the amount of classes it touches made it difficult to write tests to cover it fully. However, despite the gap in this class we adequately met our target of 90% coverage. Our main unit testing strategy was to cover as many integral parts of the architecture while not over covering certain objects and methods.

![Code Coverage Report Entity](CoverageScreenshots/CodeCoverageSprint4-Entity.png) 

To begin, our entity elements have 99% coverage. The only notable gap is in the .equals method of the User class. Otherwise, all elements are tested properly in this section.

![Code Coverage Report Controller](CoverageScreenshots/CodeCoverageSprint4-Controller.png) 

The controller elements have 98% coverage. The only prevalent gap was in the UserController class in the getHelperLeaderboard() method and is due to a lack of coverage on anonymous donations.

![Code Coverage Report Service](CoverageScreenshots/CodeCoverageSprint4-Service.png) 

The service elements have 83% coverage. As recognized in the overall coverage summary only 54% of the AccountService class was covered due to the size of the class and how connected it was to the system as a whole.

![Code Coverage Report Repository](CoverageScreenshots/CodeCoverageSprint4-Repository.png) 

The repository elements have 87% coverage. The UserFileRepository gap from last sprint still persists while the major gap for these elements comes from the SessionFileRepostiroy. Multple methods in the SessionFileRepository were not tested due to the expansiveness of the class and already meeting testing requirements.

![Code Coverage Report UfundApi](CoverageScreenshots/CodeCoverageSprint4-UfundApi.png) 

The uFundApi class has 90% coverage, which is expected due to the lack of coverage on the main call. This gap will most likely not be fixed in future sprints.

![Code Coverage Report Interceptor](CoverageScreenshots/CodeCoverageSprint4-Interceptor.png) 

Since the interceptor section consists of just the LogInterceptor now it was very easy to reach 100% coverage when compared to the states of the interceptor section in previous sprints.

![Code Coverage Report Security](CoverageScreenshots/CodeCoverageSprint4-Security.png) 

The Security section reached 98% coverage, with the main gap being in the token class. The hashing function of the token class was difficult to cover fully due to the expansiveness of possiblities and resulted in this gap.


## Ongoing Rationale
* 2026/09/20: 
  Sprint 1: Izzy reviews Cam's code, Cam reviews Nathan's, Nathan reviews Shaurya's, Shaurya reviews Odin's, and Odin reviews Izzy's.
* 2026/09/24: 
  Sprint 1: TC: Isabell, CC: Cameron, DC: Odin, RC: Nathan, and Future QC: Shaurya
* 2026/09/29:
  Sprint 1: Sprint 1 completed
* 2026/10/1: 
  Sprint 2: Backend Team: Cameron and Odin. Frontend Team: Shaurya and Izzy. Midfielder: Nathan
* 2026/10/8: 
  Sprint 2: Decided to only use User with a Role instead of seperate helper and manager classes
* 2026/10/21: 
  Sprint 2: Sprint 2 completed
* 2026/10/22: 
  Gave demo, biggest critic was we need to add surplus and notifications for when things are modified, deleted needs, a pop-up before need is deleted,
* 2026/10/25:
  Sprint 3: Enhancements of "Password/Sign Up" and "Donation Leaderboard" were championed for the application
* 2026/11/11
  Sprint 3: Sprint 3 completed