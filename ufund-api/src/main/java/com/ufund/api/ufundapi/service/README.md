# Project Title

Simple overview of use/purpose.

## Description

An in-depth paragraph about your project and overview of use.

### Dependencies

* Maven ver. 27
* Java ver. 25
* Spring Boot ver. 4.0.2

### Executing program

* How to run the program
* Step-by-step bullets
```
code blocks for commands
```

## Help

Any advise for common problems or issues.
```
command to run if program contains helper info
```

## Authors

Contributors names and contact info

ex. Dominique Pizzie  
ex. [@DomPizzie](https://twitter.com/dompizzie)

## Version History

* 0.2
    * Various bug fixes and optimizations
    * See [commit change]() or See [release history]()
* 0.1
    * Initial Release

## Acknowledgments

Inspiration, code snippets, etc.
* [awesome-readme](https://github.com/matiassingers/awesome-readme)
* [PurpleBooth](https://gist.github.com/PurpleBooth/109311bb0361f32d87a2)
* [dbader](https://github.com/dbader/readme-template)
* [zenorocha](https://gist.github.com/zenorocha/4526327)
* [fvcproductions](https://gist.github.com/fvcproductions/1bfc2d4aecb01a834b46)


# Helper login (creates the user if new)
HELPER=$(curl -s -X POST http://localhost:8080/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"testhelper"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
echo "Helper token: $HELPER"

# Manager login
MANAGER=$(curl -s -X POST http://localhost:8080/users/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin"}' | sed -E 's/.*"token":"([^"]+)".*/\1/')
echo "Manager token: $MANAGER"

# To see http code
W='-w \n→ %{http_code}\n'

# Empty basket → 200 {}
curl -s $W http://localhost:8080/users/basket -H "Authorization: Bearer $HELPER"

# Add 3 ipads → 200 {"2":3}
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $HELPER" -H "Content-Type: application/json" \
  -d '{"needId":2,"quantity":3}'

# Add 5 chromebooks → 200 {"1":5,"2":3}
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $HELPER" -H "Content-Type: application/json" \
  -d '{"needId":1,"quantity":5}'

# Change ipads to 4 (replaces, not adds) → 200 {"1":5,"2":4}
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $HELPER" -H "Content-Type: application/json" \
  -d '{"needId":2,"quantity":4}'

# Remove chromebooks → 200 {"2":4}
curl -s $W -X DELETE http://localhost:8080/users/basket/1 -H "Authorization: Bearer $HELPER"

# Checkout 4 ipads → 200
curl -s $W -X POST http://localhost:8080/users/checkout -H "Authorization: Bearer $HELPER"

# Basket is now empty → 200 {}
curl -s $W http://localhost:8080/users/basket -H "Authorization: Bearer $HELPER"

# Cupboard: ipads should now be 6
curl -s $W http://localhost:8080/needs -H "Authorization: Bearer $HELPER"

# Add all 6 remaining ipads → 200
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $HELPER" -H "Content-Type: application/json" \
  -d '{"needId":2,"quantity":6}'

# Checkout → 200
curl -s $W -X POST http://localhost:8080/users/checkout -H "Authorization: Bearer $HELPER"

# Cupboard: ipads should be gone, only chromebooks left
curl -s $W http://localhost:8080/needs -H "Authorization: Bearer $HELPER"

# More than the cupboard needs (25 chromebooks) → 400
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $HELPER" -H "Content-Type: application/json" \
  -d '{"needId":1,"quantity":999}'

# Zero → 400
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $HELPER" -H "Content-Type: application/json" \
  -d '{"needId":1,"quantity":0}'

# Negative → 400
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $HELPER" -H "Content-Type: application/json" \
  -d '{"needId":1,"quantity":-3}'

# Need that doesn't exist → 404
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $HELPER" -H "Content-Type: application/json" \
  -d '{"needId":9999,"quantity":1}'

# Checkout with an empty basket → 409
curl -s $W -X POST http://localhost:8080/users/checkout -H "Authorization: Bearer $HELPER"

# Removing something not in the basket → 200 (nothing to remove isn't an error)
curl -s $W -X DELETE http://localhost:8080/users/basket/9999 -H "Authorization: Bearer $HELPER"

# No token → 403
curl -s $W http://localhost:8080/users/basket

# Fake token → 403
curl -s $W http://localhost:8080/users/basket -H "Authorization: Bearer not-a-real-token"

# Manager trying to use a basket → 403
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $MANAGER" -H "Content-Type: application/json" \
  -d '{"needId":1,"quantity":1}'

curl -s $W -X POST http://localhost:8080/users/checkout -H "Authorization: Bearer $MANAGER"

# Helper trying to delete a need from the cupboard → 403
curl -s $W -X DELETE http://localhost:8080/needs/chromebooks -H "Authorization: Bearer $HELPER"

# No token → 403
curl -s $W http://localhost:8080/users/basket

# Fake token → 403
curl -s $W http://localhost:8080/users/basket -H "Authorization: Bearer not-a-real-token"

# Manager trying to use a basket → 403
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $MANAGER" -H "Content-Type: application/json" \
  -d '{"needId":1,"quantity":1}'

curl -s $W -X POST http://localhost:8080/users/checkout -H "Authorization: Bearer $MANAGER"

# Helper trying to delete a need from the cupboard → 403
curl -s $W -X DELETE http://localhost:8080/needs/chromebooks -H "Authorization: Bearer $HELPER"

# Helper adds 20 chromebooks → 200
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $HELPER" -H "Content-Type: application/json" \
  -d '{"needId":1,"quantity":20}'

# Manager lowers chromebooks to 10 → 200
curl -s $W -X PUT http://localhost:8080/needs/1 \
  -H "Authorization: Bearer $MANAGER" -H "Content-Type: application/json" \
  -d '{"id":1,"name":"chromebooks","cost":200.0,"quantity":10,"type":"Electronics"}'

# Helper views basket → 200 {"1":10}   (capped from 20 to 10)
curl -s $W http://localhost:8080/users/basket -H "Authorization: Bearer $HELPER"

# Manager deletes chromebooks → 200
curl -s $W -X DELETE http://localhost:8080/needs/chromebooks -H "Authorization: Bearer $MANAGER"

# Helper views basket → 200 {}   (removed because it no longer exists)
curl -s $W http://localhost:8080/users/basket -H "Authorization: Bearer $HELPER"

# Add something
curl -s $W -X PUT http://localhost:8080/users/basket \
  -H "Authorization: Bearer $HELPER" -H "Content-Type: application/json" \
  -d '{"needId":1,"quantity":2}'