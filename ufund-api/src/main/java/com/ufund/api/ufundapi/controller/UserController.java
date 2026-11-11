package com.ufund.api.ufundapi.controller;

import java.util.List;
import java.util.Map;
import java.util.Optional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
 
import org.springframework.http.HttpStatus;
import static org.springframework.http.MediaType.APPLICATION_JSON_VALUE;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.interceptor.RoleRequired;
import com.ufund.api.ufundapi.interceptor.UserInterceptor;
import com.ufund.api.ufundapi.service.AlertService;
import com.ufund.api.ufundapi.service.BasketService;
import com.ufund.api.ufundapi.service.ContributionService;
import com.ufund.api.ufundapi.service.UserService;

@RestController
@RequestMapping("/users")
/**
 * Handles logging in and out, in addition to verifying who is logged in.
 * UserController
 */
public class UserController {
    private final UserService userService;
    private final BasketService basketService;
    private final AlertService alertService;
    private final ContributionService contributionService;

    /**
     * Constructs the UserController with the given UserService.
     * @param userService used to log users in and out
     */
    public UserController(UserService userService, BasketService basketService, ContributionService contributionService, AlertService alertService) {
        this.userService = userService;
        this.basketService = basketService;
        this.alertService = alertService;
        this.contributionService = contributionService;
    }

    /**
     * Body of a login request.
     * 
     * @param username | the username of the user logging in
     */
    public record LoginRequest(String username) {}

    /**
     * Represents the body of a request to the user basket
     *
     * @param needId | The ID of the need to add to the basket
     * @param quantity | The quantity of the need to add to the basket
     */
    public record BasketRequest(long needId, long quantity) {}
    /**
     * 
     * CheckoutRequest
     * @param anonymous | Is user anonymous?
     */
    public record CheckoutRequest(boolean anonymous) {}
    /**
     * Logs a user in with the matching username
     * LoginResponse
     * @param token | the token corresponding to the current authentication session
     * @param username | the username of the logged-in user
     * @param role
     */
    public record LoginResponse(String token, String username, Role role, long id) {}

    /**
     * Represents a helper and their total contributions.
     */
    public record HelperContribution(long userId, String username, double totalContribution) {}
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
        return ResponseEntity.ok(new LoginResponse(session.get().token(), user.getUsername(), user.getRole(), user.getId()));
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
        return ResponseEntity.ok(new LoginResponse(token, user.getUsername(), user.getRole(), user.getId()));
    }

    @RoleRequired(Role.HELPER)
    @GetMapping(value = "/basket", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Long, Long>> getBasket(@RequestAttribute(UserInterceptor.USER) User user) {
        return ResponseEntity.ok(basketService.getBasket(user.getId()));
    }

    @RoleRequired(Role.HELPER)
    @PutMapping(value = "/basket", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Long, Long>> setBasketItem(@RequestAttribute(UserInterceptor.USER) User user,
                                                        @RequestBody BasketRequest request) {
        return switch (basketService.addItemToBasket(user.getId(), request.needId(), request.quantity())) {
            case CLEAR -> ResponseEntity.ok(basketService.getBasket(user.getId()));
            case NEED_NOT_FOUND, USER_NOT_FOUND -> ResponseEntity.notFound().build();
            case QUANTITY_ERROR -> ResponseEntity.badRequest().build();
        };
    }

    @RoleRequired(Role.HELPER)
    @GetMapping(value = "/alerts", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<String>> getAlerts(@RequestAttribute(UserInterceptor.USER) User user) {
        long userId = user.getId();
        return ResponseEntity.ok(alertService.getMessages(basketService.getBasket(userId),userId));
    }

    @RoleRequired(Role.HELPER)
    @DeleteMapping(value = "/basket/{needId}", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Long, Long>> removeBasketItem(@RequestAttribute(UserInterceptor.USER) User user,
                                                            @PathVariable long needId) {
        basketService.removeItemFromBasket(user.getId(), needId);
        return ResponseEntity.ok(basketService.getBasket(user.getId()));
    }

    @RoleRequired(Role.HELPER)
    @PostMapping("/checkout")
    public ResponseEntity<Void> checkout(
            @RequestAttribute(UserInterceptor.USER) User user,
            @RequestBody(required = false) CheckoutRequest request) {

        boolean anonymous = request != null && request.anonymous();

        return basketService.checkout(user.getId(), anonymous)
            ? ResponseEntity.ok().build()
            : ResponseEntity.status(HttpStatus.CONFLICT).build();
    }
    
    /**
     * Retrieves all helpers ranked by their total contributions.
     * Only managers can access the leaderboard.
     * @return A list of helpers sorted from highest contribution to lowest
     */
    @GetMapping(value = "/helpers", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<HelperContribution>> getHelperLeaderboard() {
        List<User> helpers = userService.getAllHelpers();
        Map<Long, Double> totals = contributionService.getAllContributionTotals();

        List<HelperContribution> leaderboard = new ArrayList<>();


        for (User helper : helpers) {
            double total = totals.getOrDefault(helper.getId(), 0.0);

            leaderboard.add(new HelperContribution(
                helper.getId(),
                helper.getUsername(),
                total
            ));
        }

        leaderboard.sort(Comparator.comparingDouble(HelperContribution::totalContribution).reversed());
        System.out.println("======================================================================================");
        System.out.println(leaderboard);

        return ResponseEntity.ok(leaderboard);
    }
}
