Other files used:
    UserService - Used to get the list of users ranked by contribution


Specifications and Notes:
    This page shows the list of users in the order of the amount they have contributed to the ufund.
    The list is retrieved through a user service object that sends an HTTP request to the API. The list
    that is returned contains users in decending order of contribution formatted as:

        [userId, username, totalContributed]

    Once the request receives a response, the list returned is stored in the 'users' variable, which the 
    html loops through to display each user and their information (contribution amount and name). 


HTTP Request:
    - http://localhost:8080/users/helpers