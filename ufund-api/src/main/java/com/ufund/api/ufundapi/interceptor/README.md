
# LogInterceptor

This file is responsible for intercepting all HTTP requests and logging the request, URI, and response.
The log interceptor will let in any valid HTTP request at the moment and log it, but that will change in the future when we implement an authentication interceptor.

## Description

Within the U-Fund project the LogInterceptor is responsible for keep track of what requests come in and what responses come out of the application. The LogInterceptor intercepts the HTTP requests before it hits the controller and logs the HTTP method and URI, then lets it continue onto the controller. Once a response has been distributed for the request the LogInterceptor will intercept the response and log it. So the logs you see when you have a terminal running Spring Boot is the log interceptor displaying the request that comes in and the response that goes out. 
- This class will most likely not need to be changed much throughout the project, it's just useful to knwo once we create other interceptors.

### Dependencies

* Maven ver. 27
* Java ver. 25
* Spring Boot ver. 4.0.2

### Executing program

N/A

## Help

N/A

## Authors

* Cameron Mock
* SWEN Faculty

## Version History

* ver. 1.0
    * Copied over from the LogInterceptor implemented in heros with minor changes (ex: comments).

## Acknowledgments

* [Packt-Resource] https://www.packtpub.com/en-us/learning/how-to-tutorials/using-events-interceptors-and-logging-services/