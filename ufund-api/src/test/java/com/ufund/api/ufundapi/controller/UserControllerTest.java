package com.ufund.api.ufundapi.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;


import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.List;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import com.ufund.api.ufundapi.controller.UserController.BasketRequest;
import com.ufund.api.ufundapi.controller.UserController.LoginRequest;
import com.ufund.api.ufundapi.controller.UserController.LoginResponse;
import com.ufund.api.ufundapi.entity.FundingBasket;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.repository.UserRepository;
import com.ufund.api.ufundapi.service.BasketService;
import com.ufund.api.ufundapi.service.UserService;
import com.ufund.api.ufundapi.service.AlertService;
import com.ufund.api.ufundapi.service.BasketService.Condition;
import com.ufund.api.ufundapi.controller.UserController.CheckoutRequest;
import com.ufund.api.ufundapi.service.ContributionService;
import com.ufund.api.ufundapi.controller.UserController.HelperContribution;

@Tag ("API-layer")
public class UserControllerTest {
    private UserController userController;
    private UserService userServiceMOCK;
    private UserRepository userRepositoryMOCK;
    private BasketService basketServiceMOCK;
    
    private AlertService alertServiceMOCK;
    private ContributionService contributionServiceMOCK;

    private LoginRequest loginRequest;
    private LoginResponse loginResponse;
    private BasketRequest basketRequest;

    private User user;
    private FundingBasket basket;
    private Need need;


    @BeforeEach
    public void setupUserGroup(){
        userRepositoryMOCK = mock(UserRepository.class);
        userServiceMOCK = mock(UserService.class);
        basketServiceMOCK = mock(BasketService.class);
        alertServiceMOCK = mock(AlertService.class);
        contributionServiceMOCK = mock(ContributionService.class);
        userController = new UserController(userServiceMOCK, basketServiceMOCK, contributionServiceMOCK,alertServiceMOCK);

        user = new User("PNThrop", 0, Role.HELPER);
        basket = new FundingBasket();
        need = new Need("tst", 0, 0, null, 0);

        basketRequest = new BasketRequest(0, 0);
    }

    @Test 
    public void loginSuccess(){
        when(userServiceMOCK.login(user.getUsername())).thenReturn(Optional.of(new UserService.Session(null, user)));
        loginRequest = new LoginRequest(user.getUsername());

        ResponseEntity<LoginResponse> response = userController.login(loginRequest);
        assertEquals(new LoginResponse(null, user.getUsername(), user.getRole(), user.getId()), response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    @Test 
    public void loginNull(){
        ResponseEntity<LoginResponse> response = userController.login(null);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }
    @Test 
    public void loginEmpty(){
        when(userServiceMOCK.login(user.getUsername())).thenReturn(Optional.empty());
        loginRequest = new LoginRequest(user.getUsername());

        ResponseEntity<LoginResponse> response = userController.login(loginRequest);
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
    }

    @Test 
    public void logoutTest(){
        when(userServiceMOCK.logout(null)).thenReturn(true);

        ResponseEntity<Void> response = userController.logout(null);
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test 
    public void meTest(){
        ResponseEntity<LoginResponse> response = userController.me(user, null);
        assertEquals(new LoginResponse(null, user.getUsername(), user.getRole(), user.getId()), response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }

    @Test 
    public void getBasketSuccess(){
        when(basketServiceMOCK.getBasket(user.getId())).thenReturn(basket.getBasketNeeds());
        
        ResponseEntity<Map<Long, Long>> response = userController.getBasket(user);
        assertEquals(basket.getBasketNeeds(), response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }


    @Test
    public void getAlerts_success() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        Map<Long, Long> basket = Map.of(10L, 2L, 20L, 1L);
        List<String> messages = List.of(
            "Price changed",
            "Need fulfilled"
        );

        when(basketServiceMOCK.getBasket(1L)).thenReturn(basket);
        when(alertServiceMOCK.getMessages(basket, 1L))
            .thenReturn(messages);

        ResponseEntity<List<String>> response =
            userController.getAlerts(user);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(messages, response.getBody());
    }

    @Test
    public void getAlerts_noAlerts_success() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        Map<Long, Long> basket = Map.of(10L, 2L);

        when(basketServiceMOCK.getBasket(1L)).thenReturn(basket);
        when(alertServiceMOCK.getMessages(basket, 1L))
            .thenReturn(List.of());

        ResponseEntity<List<String>> response =
            userController.getAlerts(user);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }

    @Test
    public void getAlerts_emptyBasket_success() {
        User user = mock(User.class);
        when(user.getId()).thenReturn(1L);

        when(basketServiceMOCK.getBasket(1L)).thenReturn(Map.of());
        when(alertServiceMOCK.getMessages(Map.of(), 1L))
            .thenReturn(List.of());

        ResponseEntity<List<String>> response =
            userController.getAlerts(user);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }


    @Test 
    public void setBasketItemTest(){
        when(basketServiceMOCK.addItemToBasket(user.getId(), basketRequest.needId(), basketRequest.quantity())).thenReturn(Condition.CLEAR);
        
        ResponseEntity<Map<Long, Long>> response = userController.setBasketItem(user, basketRequest);
        assertEquals(basket.getBasketNeeds(), response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    @Test 
    public void setBasketItemNeedNotFound(){
        when(basketServiceMOCK.addItemToBasket(user.getId(), basketRequest.needId(), basketRequest.quantity())).thenReturn(Condition.NEED_NOT_FOUND);
        
        ResponseEntity<Map<Long, Long>> response = userController.setBasketItem(user, basketRequest);
        assertEquals(ResponseEntity.notFound().build(), response);
    }
     @Test 
    public void setBasketItemUserNotFound(){
        when(basketServiceMOCK.addItemToBasket(user.getId(), basketRequest.needId(), basketRequest.quantity())).thenReturn(Condition.USER_NOT_FOUND);
        
        ResponseEntity<Map<Long, Long>> response = userController.setBasketItem(user, basketRequest);
        assertEquals(ResponseEntity.notFound().build(), response);
    }
     @Test 
    public void setBasketItemQtyErr(){
        when(basketServiceMOCK.addItemToBasket(user.getId(), basketRequest.needId(), basketRequest.quantity())).thenReturn(Condition.QUANTITY_ERROR);
        
        ResponseEntity<Map<Long, Long>> response = userController.setBasketItem(user, basketRequest);
        assertEquals(ResponseEntity.badRequest().build(), response);
    }


    @Test 
    public void removeBasketItemTest(){
        when(basketServiceMOCK.getBasket(user.getId())).thenReturn(basket.getBasketNeeds());
        
        ResponseEntity<Map<Long, Long>> response = userController.removeBasketItem(user,need.getId());
        assertEquals(basket.getBasketNeeds(), response.getBody());
        assertEquals(HttpStatus.OK, response.getStatusCode());
    }


    @Test 
    public void checkoutSuccess(){
        CheckoutRequest request = new CheckoutRequest(false);
        when(basketServiceMOCK.checkout(user.getId(), false)).thenReturn(true);

        ResponseEntity<Void> response = userController.checkout(user, request);
        assertEquals(ResponseEntity.ok().build(), response);
    }
    @Test
    public void checkoutAnonymousSuccess(){
        CheckoutRequest request = new CheckoutRequest(true);
        when(basketServiceMOCK.checkout(user.getId(), true)).thenReturn(true);

        ResponseEntity<Void> response = userController.checkout(user, request);
        assertEquals(ResponseEntity.ok().build(), response);
    }

        // ----- getHelperLeaderboard -----

    @Test
    public void getHelperLeaderboard_success() {
        // Setup
        User helper1 = new User("Helper1", 1L, Role.HELPER);
        User helper2 = new User("Helper2", 2L, Role.HELPER);
        User helper3 = new User("Helper3", 3L, Role.HELPER);

        when(userServiceMOCK.getAllHelpers()).thenReturn(List.of(helper1, helper2, helper3));
        when(contributionServiceMOCK.getAllContributionTotals()).thenReturn(
            Map.of(1L, 100.0, 2L, 300.0, 3L, 200.0)
        );

        // Invoke
        ResponseEntity<List<HelperContribution>> response = userController.getHelperLeaderboard();

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(
            new HelperContribution(2L, "Helper2", 300.0),
            new HelperContribution(3L, "Helper3", 200.0),
            new HelperContribution(1L, "Helper1", 100.0)
        ), response.getBody());
    }

    @Test
    public void getHelperLeaderboard_noContributions() {
        // Setup
        User helper1 = new User("Helper1", 1L, Role.HELPER);
        User helper2 = new User("Helper2", 2L, Role.HELPER);

        when(userServiceMOCK.getAllHelpers()).thenReturn(List.of(helper1, helper2));
        when(contributionServiceMOCK.getAllContributionTotals()).thenReturn(Map.of());

        // Invoke
        ResponseEntity<List<HelperContribution>> response = userController.getHelperLeaderboard();

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(List.of(
            new HelperContribution(1L, "Helper1", 0.0),
            new HelperContribution(2L, "Helper2", 0.0)
        ), response.getBody());
    }

    @Test
    public void getHelperLeaderboard_noHelpers() {
        // Setup
        when(userServiceMOCK.getAllHelpers()).thenReturn(List.of());
        when(contributionServiceMOCK.getAllContributionTotals()).thenReturn(Map.of());

        // Invoke
        ResponseEntity<List<HelperContribution>> response = userController.getHelperLeaderboard();

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }
}
