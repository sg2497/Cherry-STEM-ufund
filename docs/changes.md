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


CURLING (for Manager):
    - First we need to verify that we are the manager using the following lines of curl to first create save bearer for the token that we can use on each curl line, this is the TOKEN=$
    1. $TOKEN = (Invoke-RestMethod -Method Post -Uri http://localhost:8080/users/login -ContentType "application/json" -Body '{"username":"admin"}').token
    curl.exe -s -w "`n%{http_code}`n" http://localhost:8080/users/me -H "Authorization: Bearer $TOKEN"
        - The following statement will create a TOKEN bearer, which is basically like a variable we will use in BASH to verify the user credentials. If you get a 200 status in return then you're all good.
        - Also the "Authorization: Bearer $TOKEN" will now be used on every curl line to input the credentials of the current user
            - Authorization is just the HTTP header for the credentials
            - Bearer tells the controller what kind of credential is being provided (in this cases a bearer)
                - The bearer basically just means that whoever holds this token is allowed to have their request verified.
            - Then $TOKEN means the actual token value that was set in the first line it's basically a variable that holds the long string that the token is
                - The $ represents that we're getting a variable value


    2. '{"name":"chromebooks","cost":200,"quantity":25,"type":"Electronics"}' | curl.exe -s -w "`n%{http_code}`n" -X POST http://localhost:8080/needs -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '@-'
        - Aftweards everything should work as intended you just have to keep including the Authorization header because HTTP can't just remember who the current session is and keep applying that, you basically have to remind it each time
    
    3. '{"name":"ipads","cost":100,"quantity":10,"type":"Electronics"}' | curl.exe -s -w "`n%{http_code}`n" -X POST http://localhost:8080/needs -H "Authorization: Bearer $TOKEN" -H "Content-Type: application/json" -d '@-'
        - Oh also -w "\n%{http_code}\n" is super useful in the curl request it will return the status code so you don't have to keep looking between terminal windows.
    
    4.
    
