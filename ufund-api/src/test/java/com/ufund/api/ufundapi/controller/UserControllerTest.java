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

        when(basketServiceMOCK.peekBasket(1L)).thenReturn(basket);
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
    @Test
    public void checkoutFailure() {
        // Setup
        CheckoutRequest request = new CheckoutRequest(false);

        when(basketServiceMOCK.checkout(user.getId(), false))
            .thenReturn(false);

        // Invoke
        ResponseEntity<Void> response = userController.checkout(user, request);

        // Analyze
        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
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
    @Test
    public void meTest() {
        // Invoke
        ResponseEntity<AuthController.UserResponse> response = userController.me(user);

        // Check
        assertEquals(
            new AuthController.UserResponse(
                user.getId(),
                user.getUsername(),
                user.getRole()
            ),
            response.getBody()
        );

        assertEquals(HttpStatus.OK, response.getStatusCode());
    }
    @Test
    public void getHelperLeaderboard_empty() {
        // Setup
        when(userServiceMOCK.getAllHelpers()).thenReturn(List.of());
        when(contributionServiceMOCK.getAllContributionTotals())
            .thenReturn(Map.of());

        // Invoke
        ResponseEntity<List<UserController.HelperContribution>> response =
            userController.getHelperLeaderboard();

        // Check
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(0, response.getBody().size());
    }
    @Test
    public void getHelperLeaderboard_helperHasNoContributions() {
        // Setup
        User helper = new User("Helper1", 1L, Role.HELPER);

        when(userServiceMOCK.getAllHelpers()).thenReturn(List.of(helper));
        when(contributionServiceMOCK.getAllContributionTotals())
            .thenReturn(Map.of());

        // Invoke
        ResponseEntity<List<UserController.HelperContribution>> response =
            userController.getHelperLeaderboard();

        // Check
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(1, response.getBody().size());
        assertEquals(0.0, response.getBody().get(0).totalContribution());
    }
    @Test
    public void getHelperLeaderboard_sortedHighestFirst() {
        // Setup
        User helper1 = new User("Helper1", 1L, Role.HELPER);
        User helper2 = new User("Helper2", 2L, Role.HELPER);

        when(userServiceMOCK.getAllHelpers())
            .thenReturn(List.of(helper1, helper2));

        when(contributionServiceMOCK.getAllContributionTotals())
            .thenReturn(Map.of(
                1L, 10.0,
                2L, 50.0
            ));

        // Invoke
        ResponseEntity<List<UserController.HelperContribution>> response =
            userController.getHelperLeaderboard();

        // Check
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(2L, response.getBody().get(0).userId());
        assertEquals(50.0, response.getBody().get(0).totalContribution());
        assertEquals(1L, response.getBody().get(1).userId());
        assertEquals(10.0, response.getBody().get(1).totalContribution());
    }
    @Test
    public void removeBasketItem_emptyBasket_success() {
        // Setup
        when(basketServiceMOCK.getBasket(user.getId()))
            .thenReturn(Map.of());

        // Invoke
        ResponseEntity<Map<Long, Long>> response =
            userController.removeBasketItem(user, need.getId());

        // Analyze
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertTrue(response.getBody().isEmpty());
    }
}
