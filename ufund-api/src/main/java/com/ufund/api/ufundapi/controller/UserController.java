package com.ufund.api.ufundapi.controller;

import java.util.List;
import java.util.Map;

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
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.RequestAttribute; 

import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.interceptor.RoleRequired;
import com.ufund.api.ufundapi.security.CurrentUser;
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
     * Represents a helper and their total contributions.
     */
    public record HelperContribution(long userId, String username, double totalContribution) {}


    @GetMapping(value = "/me", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<AuthController.UserResponse> me(@CurrentUser User user) {
        return ResponseEntity.ok(new AuthController.UserResponse(user.getId(), user.getUsername(), user.getRole()));
    }

    @RoleRequired(Role.HELPER)
    @GetMapping(value = "/basket", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Long, Long>> getBasket(@CurrentUser User user) {
        return ResponseEntity.ok(basketService.getBasket(user.getId()));
    }

    @RoleRequired(Role.HELPER)
    @PutMapping(value = "/basket", consumes = APPLICATION_JSON_VALUE, produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Long, Long>> setBasketItem(@CurrentUser User user,
                                                        @RequestBody BasketRequest request) {
        return switch (basketService.addItemToBasket(user.getId(), request.needId(), request.quantity())) {
            case CLEAR -> ResponseEntity.ok(basketService.getBasket(user.getId()));
            case NEED_NOT_FOUND, USER_NOT_FOUND -> ResponseEntity.notFound().build();
            case QUANTITY_ERROR -> ResponseEntity.badRequest().build();
        };
    }

    @RoleRequired(Role.HELPER)
    @GetMapping(value = "/alerts", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<List<String>> getAlerts(@CurrentUser User user) {
        long userId = user.getId();
        List<String> msgs = alertService.getMessages(basketService.peekBasket(userId), userId);
        return ResponseEntity.ok(msgs);
    }

    @RoleRequired(Role.HELPER)
    @DeleteMapping(value = "/basket/{needId}", produces = APPLICATION_JSON_VALUE)
    public ResponseEntity<Map<Long, Long>> removeBasketItem(@CurrentUser User user,
                                                            @PathVariable long needId) {
        basketService.removeItemFromBasket(user.getId(), needId);
        return ResponseEntity.ok(basketService.getBasket(user.getId()));
    }

    @RoleRequired(Role.HELPER)
    @PostMapping("/checkout")
    public ResponseEntity<Void> checkout(
            @CurrentUser User user,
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
            
            double anonymousTotal = totals.getOrDefault(-helper.getId(), 0.0);

            if (anonymousTotal > 0) {
                leaderboard.add(new HelperContribution(
                    -helper.getId(),
                    "Anonymous",
                    anonymousTotal
                ));
            }
        }

        leaderboard.sort(Comparator.comparingDouble(HelperContribution::totalContribution).reversed());

        return ResponseEntity.ok(leaderboard);
    }
}
