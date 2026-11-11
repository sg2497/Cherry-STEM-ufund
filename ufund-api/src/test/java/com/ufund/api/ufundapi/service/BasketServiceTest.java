package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.Role;
import com.ufund.api.ufundapi.entity.User;
import com.ufund.api.ufundapi.service.BasketService.Condition;
import com.ufund.api.ufundapi.service.AlertService;


import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Unit tests for the BasketService class.
 * These tests are a lot of verifying how the basket and the cupboard affect eachother
 * @author Cameron Mock
 */
@Tag("Business-layer")
public class BasketServiceTest {

    private BasketService basketService;
    private UserService userServiceMock;
    private NeedService needServiceMock;
    
    private AlertService alertServiceMock;

    private User testHelper;
    private Need ipads;        // id 2, 10 needed
    private Need chromebooks;  // id 1, 25 needed

    @BeforeEach
    public void beforeEach() {

        // Initialize mocks and the service under test
        userServiceMock = mock(UserService.class);
        needServiceMock = mock(NeedService.class);
        
        alertServiceMock = mock(AlertService.class);
        basketService = new BasketService(userServiceMock, needServiceMock,alertServiceMock);

        // Create test data
        testHelper = new User("Helper1", 1L, Role.HELPER);
        ipads = new Need("ipads", 100.0, 10L, "Electronics", 2L);
        chromebooks = new Need("chromebooks", 200.0, 25L, "Electronics", 1L);

        // Configure mock behavior for retrieving users and needs by ID
        when(userServiceMock.getById(1L)).thenReturn(Optional.of(testHelper));
        when(needServiceMock.get(2L)).thenReturn(Optional.of(ipads));
        when(needServiceMock.get(1L)).thenReturn(Optional.of(chromebooks));

        // Make the mocked UserService basket methods actually change the helper's
        // basket, so tests can check what the basket looks like afterwards.
        // This simulates the behavior of the real UserService methods.
        when(userServiceMock.addToBasket(eq(1L), anyLong(), anyLong())).thenAnswer(invocation -> {
            testHelper.getBasket().addNeed(invocation.getArgument(1), invocation.getArgument(2));
            return Optional.of(testHelper);
        });
        when(userServiceMock.removeFromBasket(eq(1L), anyLong())).thenAnswer(invocation -> {
            testHelper.getBasket().removeNeed(invocation.getArgument(1));
            return Optional.of(testHelper);
        });
        when(userServiceMock.clearBasket(eq(1L))).thenAnswer(invocation -> {
            testHelper.getBasket().clear();
            return Optional.of(testHelper);
        });
    }

    // ----- addItemToBasket -----

    @Test
    public void addItemToBasket_valid_clear() {
        // Invoke
        Condition result = basketService.addItemToBasket(1L, 2L, 3L);

        // Analyze
        assertEquals(Condition.CLEAR, result);
        verify(userServiceMock).addToBasket(1L, 2L, 3L);
        assertEquals(Map.of(2L, 3L), testHelper.getBasket().getBasketNeeds());
    }

    @Test
    public void addItemToBasket_exactlyAllNeeded_clear() {
        // Invoke: 10 ipads are needed, so asking for all 10 is allowed
        Condition result = basketService.addItemToBasket(1L, 2L, 10L);

        // Analyze
        assertEquals(Condition.CLEAR, result);
        verify(userServiceMock).addToBasket(1L, 2L, 10L);
    }

    @Test
    public void addItemToBasket_moreThanNeeded_quantityError() {
        // Invoke: only 10 ipads are needed
        Condition result = basketService.addItemToBasket(1L, 2L, 11L);

        // Analyze
        assertEquals(Condition.QUANTITY_ERROR, result);
        verify(userServiceMock, never()).addToBasket(anyLong(), anyLong(), anyLong());
    }

    @Test
    public void addItemToBasket_zero_quantityError() {
        // Invoke
        Condition result = basketService.addItemToBasket(1L, 2L, 0L);

        // Analyze
        assertEquals(Condition.QUANTITY_ERROR, result);
        verify(userServiceMock, never()).addToBasket(anyLong(), anyLong(), anyLong());
    }

    @Test
    public void addItemToBasket_negative_quantityError() {
        // Invoke
        Condition result = basketService.addItemToBasket(1L, 2L, -5L);

        // Analyze
        assertEquals(Condition.QUANTITY_ERROR, result);
        verify(userServiceMock, never()).addToBasket(anyLong(), anyLong(), anyLong());
    }

    @Test
    public void addItemToBasket_needNotFound() {
        // Setup
        when(needServiceMock.get(99L)).thenReturn(Optional.empty());

        // Invoke
        Condition result = basketService.addItemToBasket(1L, 99L, 1L);

        // Analyze
        assertEquals(Condition.NEED_NOT_FOUND, result);
        verify(userServiceMock, never()).addToBasket(anyLong(), anyLong(), anyLong());
    }

    @Test
    public void addItemToBasket_userNotFound() {
        // Setup
        when(userServiceMock.getById(42L)).thenReturn(Optional.empty());

        // Invoke
        Condition result = basketService.addItemToBasket(42L, 2L, 1L);

        // Analyze: stops before even looking up the need
        assertEquals(Condition.USER_NOT_FOUND, result);
        verify(needServiceMock, never()).get(anyLong());
        verify(userServiceMock, never()).addToBasket(anyLong(), anyLong(), anyLong());
    }

    // ----- removeItemFromBasket -----

    @Test
    public void removeItemFromBasket_valid_removed() {
        // Setup
        testHelper.getBasket().addNeed(2L, 3L);
        testHelper.getBasket().addNeed(1L, 5L);

        // Invoke
        basketService.removeItemFromBasket(1L, 2L);

        // Analyze: only the removed need is gone
        verify(userServiceMock).removeFromBasket(1L, 2L);
        assertEquals(Map.of(1L, 5L), testHelper.getBasket().getBasketNeeds());
    }

    // ----- getBasket -----

    @Test
    public void getBasket_allValid_unchanged() {
        // Setup
        testHelper.getBasket().addNeed(2L, 3L);
        testHelper.getBasket().addNeed(1L, 5L);

        // Invoke
        Map<Long, Long> basket = basketService.getBasket(1L);

        // Analyze: nothing needed fixing, so no changes were made
        assertEquals(Map.of(2L, 3L, 1L, 5L), basket);
        verify(userServiceMock, never()).removeFromBasket(anyLong(), anyLong());
        verify(userServiceMock, never()).addToBasket(anyLong(), anyLong(), anyLong());
    }

    @Test
    public void getBasket_empty_empty() {
        // Invoke
        Map<Long, Long> basket = basketService.getBasket(1L);

        // Analyze
        assertTrue(basket.isEmpty());
    }

    @Test
    public void getBasket_needDeletedFromCupboard_removed() {
        // Setup: need 99 was funded or deleted after the helper added it
        testHelper.getBasket().addNeed(99L, 3L);
        testHelper.getBasket().addNeed(2L, 4L);
        when(needServiceMock.get(99L)).thenReturn(Optional.empty());

        // Invoke
        Map<Long, Long> basket = basketService.getBasket(1L);

        // Analyze
        verify(userServiceMock).removeFromBasket(1L, 99L);
        assertEquals(Map.of(2L, 4L), basket);
    }

    @Test
    public void getBasket_quantityAboveCupboard_capped() {
        // Setup: helper has 8 ipads, but another helper funded some and only 5 are still needed
        testHelper.getBasket().addNeed(2L, 8L);
        Need reducedIpads = new Need("ipads", 100.0, 5L, "Electronics", 2L);
        when(needServiceMock.get(2L)).thenReturn(Optional.of(reducedIpads));

        // Invoke
        Map<Long, Long> basket = basketService.getBasket(1L);

        // Analyze
        verify(userServiceMock).addToBasket(1L, 2L, 5L);
        assertEquals(Map.of(2L, 5L), basket);
    }

    @Test
    public void getBasket_removedAndCappedTogether() {
        // Setup
        testHelper.getBasket().addNeed(99L, 1L);   // deleted from the cupboard
        testHelper.getBasket().addNeed(2L, 8L);    // more than the 5 still needed
        testHelper.getBasket().addNeed(1L, 5L);    // fine
        when(needServiceMock.get(99L)).thenReturn(Optional.empty());
        when(needServiceMock.get(2L)).thenReturn(Optional.of(new Need("ipads", 100.0, 5L, "Electronics", 2L)));

        // Invoke
        Map<Long, Long> basket = basketService.getBasket(1L);

        // Analyze
        assertEquals(Map.of(2L, 5L, 1L, 5L), basket);
    }

    // ----- checkout -----

    @Test
    public void checkout_valid_success() {
        // Setup
        testHelper.getBasket().addNeed(2L, 3L);
        Map<Long, Long> items = Map.of(2L, 3L);
        when(needServiceMock.fund(items)).thenReturn(true);

        // Invoke
        boolean result = basketService.checkout(1L);

        // Analyze: the basket is funded, then cleared
        assertTrue(result);
        verify(needServiceMock).fund(items);
        verify(userServiceMock).clearBasket(1L);
        assertTrue(testHelper.getBasket().getBasketNeeds().isEmpty());
    }

    @Test
    public void checkout_fundFails_basketKept() {
        // Setup: the cupboard changed, so funding is refused
        testHelper.getBasket().addNeed(2L, 3L);
        when(needServiceMock.fund(anyMap())).thenReturn(false);

        // Invoke
        boolean result = basketService.checkout(1L);

        // Analyze: the basket must not be cleared if nothing was funded
        assertFalse(result);
        verify(userServiceMock, never()).clearBasket(anyLong());
        assertEquals(Map.of(2L, 3L), testHelper.getBasket().getBasketNeeds());
    }

    @Test
    public void checkout_emptyBasket_fail() {
        // Invoke
        boolean result = basketService.checkout(1L);

        // Analyze: nothing to fund, so the cupboard is never touched
        assertFalse(result);
        verify(needServiceMock, never()).fund(anyMap());
        verify(userServiceMock, never()).clearBasket(anyLong());
    }

    @Test
    public void checkout_userNotFound_fail() {
        // Setup
        when(userServiceMock.getById(42L)).thenReturn(Optional.empty());

        // Invoke
        boolean result = basketService.checkout(42L);

        // Analyze
        assertFalse(result);
        verify(needServiceMock, never()).fund(anyMap());
        verify(userServiceMock, never()).clearBasket(anyLong());
    }
}