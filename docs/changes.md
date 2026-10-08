Mock (10/4/2026 - 10/6/2026)
    - When building out our vision of the user authentication system the team decided on a robust design that implements
      a seperate pipeline for users. Basically, there will be a controller, service, repository, and interceptor for the User data type.
    - It was decided that the repository would undergo a redesign to allow for future data types to be implemented. Since the 
      user and needs are similar in how they will operate and consist of four main functions that will be implemented by dedicated
      interfaces for that data type and then a dedicated repository file. Some methods may not be directly applicable to the user in the graphical interface, but could be useful for future implementations and enhancements.
        - NOTE: In the repository the update and create methods were combined under save(), then in the Service layer implementation was built out for each individual method. In addition, the name of the save() function to write to the json file in NeedFileRepository.java was changed to writeToFile() to account for the changing function names.
    - Also creates RoleRequired alongside the UserInterceptor, which acts as a gateway when working in tandem with the UserInterceptor.
    - Created each general architectural file so that creating users functions similar to creating a need, besides that actual authentication and role checking.

Resources:
    - https://dev.to/ajinkya_shivpure/building-user-authentication-in-spring-boot-from-signup-to-login-2h1c
    - https://www.baeldung.com/spring-security-basic-authentication
        - looked into using the built-in spring security implementation but it was harder to understand for me than just expaning the system we alredy have so I chose the other design structure.
    - https://www.baeldung.com/java-custom-annotation 
        - Used this to make the RoleRequired annotation
    - https://dev.to/antozanini/how-to-implement-custom-token-based-authentication-in-spring-boot-and-kotlin-5a3m 
        - Helped me understand creating a token authenticated system.