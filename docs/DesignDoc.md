---
geometry: margin=1in
---
# PROJECT Design Documentation

> _The following template provides the headings for your Design
> Documentation.  As you edit each section make sure you remove these
> commentary 'blockquotes'; the lines that start with a > character
> and appear in the generated PDF in italics but do so only **after** all team members agree that the requirements for that section and current Sprint have been met. **Do not** delete future Sprint expectations._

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
>  _**[Sprint 2 & 4]** Provide a very brief statement about the project and the most
> important user group and user goals._

The application provides full functionality in the front and back end. Details of the design of the application and how each system interacts with others are specified in this document.

### Glossary and Acronyms
> _**[Sprint 2 & 4]** Provide a table of terms and acronyms._

| Term | Definition |
|------|------------|
| SPA | Single Page |
| SMTP | Simple Mail Transfer Protocal |
| HTTP | HyperText Transfer Protocal |
| CSRF | Cross Site Request Forgery |


## Requirements

This section describes the features of the application.

> _In this section you do not need to be exhaustive and list every
> story.  Focus on top-level features from the Vision document and
> maybe Epics and critical Stories._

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
>  _**[Sprint 4]** Provide a list of top-level Epics and/or Stories of the MVP._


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

> _**[Sprint 2 & 4]** Provide a high-level overview of the domain for this application. You
> can discuss the more important domain entities and their relationship
> to each other._

This application has 3 main entities, a funding basket, a cupboard, and users. The funding basket and the cupboard contain need entities. There are 2 different types of users, a manager and a helper. A helper can see the needs in the cupboard, but cannot edit them. A helper can edit a funding basket, and can add needs from the cupboard to the funding basket. A manager manages the needs cupboard, and can edit the needs within it. 

## Architecture and Design

This section describes the application architecture.

### Summary

The following Tiers/Layers diagram shows a high-level view of the webapp's architecture. 
**NOTE**: detailed diagrams are required in later sections of this document.
> _**[Sprint 1]** (Augment this diagram with your **own** rendition and representations of sample system classes, placing them into the appropriate Component box (blue rectangle) inside the corresponding Layer. Focus on what is currently required to support **Sprint 1 - Demo requirements**. Make sure to describe your design choices in the corresponding _**Tier Section**_ and also in the _**OO Design Principles**_ section below.)_

![The Tiers & Layers of the Architecture](architecture-tiers-and-layers.png)

The web application is built using the **Presentation**(frontend), **Application**(backend), **Data** tiered architecture. 

The Presentation (frontend) is a client‑side SPA built with Angular, using HTML, CSS, and TypeScript to deliver the user interface and handle all user interactions.

The Application (backend) tier exposes RESTful APIs, implements business logic, and uses repositories/DAOs to interact with the underlying Data tier for persistence.

The Data contains the mechanisms responsible for storing, retrieving, and managing the application’s data using low‑level storage systems.

Both the Application and Data tiers are implemented using Java and the Spring Framework, with details of their internal components provided below.


### Overview of User Interface

This section describes the web interface and flow; this is how the user views and interacts with the web application.

The main page of the UFund will be the cupboard. This will allow for user to find the needs in the cupboard. Each will display the name cost, quantity, and then type.You can search for needs as well. At the top there will be other pages to navigate to including the personal funding basket.
![Replace with your First concept of a layout for a mayor page in the User Interface](<UI Screenshots\CSMockHelper.png>)

### 
The initial design had 2 pages, a signin page and a user page. The user page had two versions, a manager and helper version. 
These are the initial mockups.
>Manager Page: 
![Replace with manager layout image](<UI Screenshots\CSMockManager.png>)

>Helper Page: 
![Replace with helper layout image](<UI Screenshots\CSMockHelper.png>)

>SignIn Page: 
![Replace with signIn layout image](<UI Screenshots\CSMockSignIn.png>)

The final interface has 5 main components a welcome page, leaderboard page, signin page, signup page, and the cupboard view 
of the current signed in user. The welcome page shows a short overview of the purpose of our ufund. The signup and signin pages 
allow for user input for creating or accessing accounts. The leaderboard is a page to store all of the contributions made by 
helpers in decending order. Finally the cupboard view is two seperate components, the user-page and either a helper-tools page or a 
manager-tools page. When a user signs in they are directed to a user page and depending on thier role a small portion on the right 
of the screen page shows thier respective tool set. For a manager this means an read to create needs. For a helpler this means thier funding basket and a message section to see any updates to needs that have happened. The signin and sign up pages have seperate components for thier query sections, this was used to divide the complexity of the front end and try to keep everything as organized as possible. 
These are the final designs that were implemented.
>Home Page: 
![Replace with home page image](<UI Screenshots\CSHome.png>)

>SignIn Page: 
![Replace with signin page image](<UI Screenshots\CSSignIn.png>)

>SignUp Page: 
![Replace with signup page image](<UI Screenshots\CSSignUp.png>)

>Helper Page: 
![Replace with helper page image](<UI Screenshots\CSHelper.png>)

>Manager Page: 
![Replace with manager page image](<UI Screenshots\CSManager.png>)

>Leaderboard Page: 
![Replace with leaderboard page image](<UI Screenshots\CSLeaderboard.png>)


Based on feedback and our own relfection on the UI, some improvements we might make given more time would be adding some more
to the home page visually, and making the alerts that show up in the messages tab a bit more visual.
### Presentation Tier
The UI starts on the welcome page, which includes a navigation bar that allows to navigate to either a leaderboard, the signin, or signup pages. The leaderboard page displays just the list total contributions made my each user, listed from highest to lowest. The signup and signin pages allow for the user to create or access their account. Once signed in, the user can see a cupboard button on the nav bar and their username along with a logout button. The users cupboard page will have the needs cupboard and either their funding basket or a place to add needs depending on thier role. If the user is a helper, they will see a list of all the needs they plan to contribute to and the total that they are planning to contribute. Their view of the cupboard will have an input box to input an amount of a need to add to their basket, and a button to add that quantity. If the user is a manager, they will see several queries for information about a need so they can add needs to the cupboard, and their view of the needs in the cupboard will have a delete and edit button so they can manipulate needs they have already created. 


> _**[Sprint 4]** You must  provide at least **2 sequence diagrams** as is relevant to a particular aspects 
> of the design that you are describing.  (**For example**, in a shopping experience application you might create a 
> sequence diagram of a customer searching for an item and adding to their cart.)
> As these can span multiple tiers, be sure to include the round-trip, starting at an HTTP request from the client-side (frontend), covering steps through the server-side (backend) and reaching data storage
> to help illustrate the end-to-end flow._

> _**[Sprint 4]** To effectively illustrate the system, you should include static **class diagrams**  where they are relevant to your design. Some additional guidance is provided below:_
 >* _Class diagrams apply to the **Application** tier and more specifically within its relevant **Layers**._
>* _A single class diagram of the entire system will not be effective. You may start with one, but will need to break it down into smaller sections to account for requirements of each of the Layer's static models below._
 >* _Correct labeling of relationships with proper notation for the relationship type, multiplicities, and navigation information will be important._
 >* _Include other details such as attributes and method signatures that you think are needed to support the level of detail in your discussion._

### Application Tier
> _**[Sprint 4]** Provide a summary of this tier of your architecture. This
> section will follow the same instructions that are given for the Presentation
> Tier above._
> 
#### API Layer
> _**[Sprint 1, 4]** Provide a summary of this architectural layer._

  The API layer is what is reponsible for receiving HTTP requests from the client and then processing those requests. The client connects to the service layer in order to work with the data in the application. The API layer validates requests to ensure only valid requests are passed to the service layer. The main class supporting this layer is NeedController.java which is what handles the requests that are HTTP that involves Need objects. It takes requests to create, retreive, update, and delete which interact with needs and then passes it onto the NeedService.java class before then return the HTTP response. It returns 200 OK if the interaction with the Need was successful, 404 NOT_FOUND if the Need could not be found/doesn't exist, or it returns a 400 BAD_REQUEST if the information that it was provided isnt valid

> _**[Sprint 1, 2, 3]** List the classes supporting this layer and provide a brief description of their purpose._

* NeedController - This class is responsible for processing requests relating to Needs and returning a HTTP status
* UserController - This class is responsible for processing requests relating to Users and returning a HTTP status
* AuthController - This class is responsible for processing requests relating to non logged in users and returning a HTTP status
* LogIntercepter - This class is responsible for capturing and logging incoming and outgoing HTTP requests
* 


> 
> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
> Note: The NeedService is not part of the API layer, but acts as the connection to the next layer
> 
![Replace with your API Layer class diagram 1, etc.](api-layer.png)

#### Business Layer
> _**[Sprint 1, 4]** Provide a summary of this architectural layer._

* The business layer is using layered structure.
* Controller layer — NeedController.java handles incoming HTTP requests such as GET, POST, PUT, and DELETE. It validates handles API requests and data input, it is the link between the front end and the backend.
* Service layer — NeedService.java contains the business logic. It communicates between the controller and repository, it contains handlers that guide actions in the repository before reutrning or storing needs.
* Repository layer — NeedRepository.java is an interface contains methods for data access, NeedFileRepository.java implements them using file storage. This layer is creates, retrives and updates the data.
* Entity layer — Need.java represents the core data structure of the model, it contaisn the need class and its methods. It defines properties like name,cost,type.
* Interceptor layer — LogInterceptor.java handles behavior such as logging HTTP requests without placing that logic directly inside the controllers.
* UfundApiApplication.java starts the Spring Boot application andWebConfig.java configures web based behavior such as registering interceptors.

> _**[Sprint 1, 2, 3]** List the classes supporting this layer and provide a brief description of their purpose._

* BasketService - This class is responsible for the business logic of the funding basket entity.
* NeedService - This class is responsible for the business logic of the need entity.
* UserService - This class is responsible for the business logic of the user entity.
* AccountService - This class is responsible for the buisness logic of AccountToken entities and creating users.
* EmailService - This class is responsible for the buisness logic of sending emails to users.
* SessionService - This class is responsible for the buisness logic of the session entity
* ContributionService - This class is responsible for the buisness logic of the contribution entity
* FundingBasket - This class is an entity that contains needs for the user's with a role of helper to access.
* Need - This class is an entity that contains information of a need that users can access and manipulate through the ui.
* User - This class is an entity that represents the user of the application who is either a helper or manager.
* AccountToken - This class is an entity that represents an account token for verification and recovery.
* Session - This class is an entity that represents a current session stored locally.
* Contribution - This class is an entity that represents a contribution made by a user.



> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
> 
![Replace with your Business Layer class diagram 1, etc.](business-layer-placeholder.png)

#### Persistence Layer
> _**[Sprint 1, 4]** Provide a summary of this architectural layer._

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


>
> _**[Sprint 1, 2, 3]** List the classes supporting this layer and provide a brief description of their purpose._



> _At appropriate places as part of this narrative provide **one** or more updated and **properly labeled**
> static models (UML class diagrams) with some details such as associations (connections) between classes, and critical attributes and methods. (**Be sure** to revisit the Static **UML Review Sheet** to ensure your class diagrams are using correct format and syntax.)_
> 
![Replace with your Persistence Layer class diagram 1, etc.](persistence-layer.png)

### Data Tier

The data tier of our architecture stores all of the information that needs to be recorded in the application. These pieces of data include the needs in the cupboard, the users that have records in the application, the contributions each user has made, and the tokens for each account (used for full authentication).

## OO Design Principles

> _**[Sprint 1]** Name and describe the initial OO Principles that your team has considered in support of your design (and implementation) for this first Sprint._


* Law of Demeter:
  *Every class in a layer only communicates with the necessary classes in the layer directly below or adjacent to said class.
  *Within the api layer, as shown in the api layer diagram, every controller only accesses the services directly related to said controller. NeedController only needs to accsess NeedService of the buisness layer and thus only talks to that.
  *Within the buisness layer, as shown in the buisness layer diagram, each service uses only its related entities. These services do at times need to interact with each other to recieve information, this notably prevents unnecessary overlapping in communication. For instance, NeedService interacts with the Need entity as well as the AlertService and ContributionService.
  *This principle of design has been crutial during the entire development. The only hiccup which came in integrating the law of demeter so deeply was figuring out how to have a basket which communicated with both needs and users. 
* Dependency Inversion:
  *Abstractions should be used to make the product more flexible.
  *Every repository uses interfaces stemming from a genaric parent Repository interface. From there interfaces are used to specify what the Repository holds and complete the generic. It is only after this that FileRepository classes were written to implement these interfaces for interaction with Json files. This flexibility allows for different formats of repositories/databases to be used.
  *The User entity does not use dependency inversion as it was decided it was simpler to have an enum variable that determined if one was a helper or manager.
* Open/Closed Principles
  *All classes and methods should be closed for modification but open to extension.
  *Through the work done for dependency inversion the Repository interfaces and classes are open to a wide range of extension through implementing the interfaces. This also means no modification for the parent interfaces are required.
* Low Coupling:
  *Minimal coupling exists across all classes.
  *No class relies on the internal logic of any other class. When interfaces are not used it is because the result of methods remain the same despite the internal logic. The NeedController uses the NeedService which then uses a NeedRepository. NeedController is not aware of NeedRepository. This allows for bugs to be identified really easily.
  *When interfaces are used, the master interface is always what is referenced. The Repository interfaces are always referenced over the FileRepository classes.

![API Layer](api-layer.png)
![Buisness Layer](business-layer-placeholder.png)

> _**[Sprint 2, 3 & 4]** Will eventually address up to **4 key OO Principles** in your final design. Follow guidance in augmenting those completed in previous Sprints as indicated to you by instructor. Be sure to include any diagrams (or clearly refer to ones elsewhere in your Tier sections above) to support your claims._



> _**[Sprint 3 & 4]** OO Design Principles should span across **all tiers.**_

## Static Code Analysis/Future Design Improvements
> _**[Sprint 4]** With the results from the Static Code Analysis exercise, 
> **Identify 3-4** areas within your code that have been flagged by the Static Code 
> Analysis Tool (SonarQube) and provide your analysis and recommendations.  
> Include any relevant screenshot(s) with each area._

> _**[Sprint 4]** Discuss **future** refactoring and other design improvements your team would explore if the team had additional time._

## Testing

### Acceptance Testing
> _**[Sprint 2 & 4]** Report on the number of user stories that have passed all their
> acceptance criteria tests, the number that have some acceptance
> criteria tests failing, and the number of user stories that
> have not had any testing yet. Highlight the issues found during
> acceptance testing and if there are any concerns._

We have 12 user stories and all of them passed all of there acceptance criteria tests.

### Unit Testing and Code Coverage
> _**[Sprint 4]** Discuss your unit testing strategy. Report on the code coverage
> achieved from unit testing of the code base. Discuss the team's
> coverage targets, why you selected those values, and how well your
> code coverage met your targets._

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