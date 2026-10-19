package com.ufund.api.ufundapi.controller;

import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
 
import java.util.Optional;
 
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.interceptor.UserInterceptor;
import com.ufund.api.ufundapi.service.UserService;

@RestController
@RequestMapping("/users")
/**
 * Handles logging in and out, in addition to verifying who is logged in.
 * UserController
 */
public class UserController {
    private final UserService userService;

    /**
     * Constructs the UserController with the given UserService.
     * @param userService used to log users in and out
     */
    public UserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * Body of a login request.
     * 
     * @param username | the username of the user logging in
     */
    public record LoginRequest(String username) {}

    /**
     * Logs a user in with the matching username
     * LoginResponse
     * @param token | the token corresponding to the current authentication session
     * @param username | the username of the logged-in user
     * @param role
     */
    public record LoginResponse(String token, String username, Role role) {}

    /**
     * Logs a user in with the provided username.
     * @param request | the request containing the username
     * @return A ResponseEntity HTTP status of OK and the sessio nif the login succeeded.
     * If username is missing or null then a BAD_REQUEST status is returned.
     */
    @PostMapping(value = "/login", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE) 
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        if (request == null){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        Optional<UserService.Session> session = userService.login(request.username());
        if (session.isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        User user = session.get().user();
        return ResponseEntity.ok(new LoginResponse(session.get().token(), user.getUsername(), user.getRole()));
    }

    /**
     * Logs the current user out by forcefully ending their session.
     * @param token | The current session token
     * @return A ResponseEntity with HTTP status of OK
     */
    @PostMapping("/logout")
    public ResponseEntity<Void> logout(@RequestAttribute(UserInterceptor.TOKEN) String token) {
        userService.logout(token);
        return ResponseEntity.ok().build();
    }

    @GetMapping(value = "/me", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<LoginResponse> me(@RequestAttribute(UserInterceptor.USER) User user, @RequestAttribute(UserInterceptor.TOKEN) String token){
        return ResponseEntity.ok(new LoginResponse(token, user.getUsername(), user.getRole()));
    }

    @PutMapping(value = "/add-to-basket", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<User> addToBasket(@RequestAttribute(UserInterceptor.USER) User user, @RequestBody Need need){
        if (user.getUsername() == null || user.getUsername().isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        if(need.getName() == null || need.getName().isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        if(need.getCost() <= 0 || need.getQuantity() <= 0){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Optional<User> userAddedNeed = userService.addToBasket(user.getUsername(), need);
        if (userAddedNeed.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).body(userAddedNeed.get());
        }
        else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @PutMapping(value = "/remove-from-basket", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<User> removeFromBasket(@RequestAttribute(UserInterceptor.USER) User user, @RequestBody Need need){
        if (user.getUsername() == null || user.getUsername().isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        if(need.getName() == null || need.getName().isEmpty()){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }
        if(need.getCost() <= 0 || need.getQuantity() <= 0){
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        }

        Optional<User> userAddedNeed = userService.removeFromBasket(user.getUsername(), need);
        if (userAddedNeed.isPresent()) {
            return ResponseEntity.status(HttpStatus.OK).body(userAddedNeed.get());
        }
        else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }
}
