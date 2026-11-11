package com.ufund.api.ufundapi.service;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.Alert.NeedStatus;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.User;

/**
 * Service class for managing baskets in the application.
 * Handles logic between the funding basket and NeedsCupboard
 */
@Service
public class BasketService {
    private final UserService userService;
    private final NeedService needService;
    private final AlertService alertService;

    // Initializes BasketService with a given UserService and NeedService
    public BasketService(UserService userService, NeedService needService, AlertService alertService) {
        this.userService = userService;
        this.needService = needService;
        this.alertService = alertService;
    }

    // Created enums for different conditions that the basket could be in on actions
    // CLEAR : Everything is good and the item can be added to the basket
    // NEED_NOT_FOUND : The specified need or user was not found
    // USER_NOT_FOUND : The specified user was not found (Not currently going to be really implemented, but if we add in deleting users in the future then maybe)
    // QUANTITY_ERROR : The specified quantity is invalid, < 1, or exceeds available quantity
    public enum Condition{ CLEAR, NEED_NOT_FOUND, USER_NOT_FOUND, QUANTITY_ERROR }

    public Condition addItemToBasket(long userId, long needId, long quantity) {
        Optional<User> user = userService.getById(userId);
        if (user.isEmpty()) {
            return Condition.USER_NOT_FOUND;
        }
        Optional<Need> need = needService.get(needId);
        if (need.isEmpty()) {
            return Condition.NEED_NOT_FOUND;
        }
        if (quantity <= 0 ) {
            return Condition.QUANTITY_ERROR;
        }

        // Check whether user already has this Need
        boolean alreadySubscribed = userService
        .getBasket(user.get())
        .containsKey(needId);

        userService.addToBasket(userId, needId, quantity);

    // Increment only for new subscribers
        if (!alreadySubscribed) {
            need.get().incrementSubscribers();
        }

        need.get().addcurrentQuantity(quantity);
        if (need.get().getcurrentQuantity() > need.get().getQuantity()) {
            String msg = needId+"in your basket is in Surplus";
            alertService.addAlert(need.get(), NeedStatus.SURPLUS,msg);

        }
        else if (need.get().getcurrentQuantity() == need.get().getQuantity()) {
            String msg = needId+"in your basket is fulfilled";
            alertService.addAlert(need.get(), NeedStatus.FULFILLED,msg);
        }

        return Condition.CLEAR; 
    }

    /**
     * Removes a need from the helper's basket
     * @param userId | The ID of the user whose basket is being modified
     * @param needId | The ID of the need to be removed from the basket
     * @return | Condition indicating the result of the operation (CLEAR, NEED_NOT_FOUND, USER_NOT_FOUND)
     */
    public void removeItemFromBasket(long userId, long needId) {
        userService.removeFromBasket(userId, needId);
        
    }

    /**
     * On retrieving the user's basket, this method ensures that the quantities in the basket do not exceed the available quantities in the cupboard and removes any needs that are no longer available.
     * @param userId | The ID of the user whose basket is being retrieved and validated
     * @return | A map of need IDs to quantities representing the user's validated funding basket
     */
    public Map<Long, Long> getBasket(long userId) {
        for (Map.Entry<Long, Long> need : userService.getById(userId).orElseThrow().getBasket().getBasketNeeds().entrySet()) {
            long needIdInBasket = need.getKey();
            long quantityInBasket = need.getValue();
            Optional<Need> needInCupboard = needService.get(needIdInBasket);

            if (needInCupboard.isEmpty()) {
                userService.removeFromBasket(userId, needIdInBasket);
            }
            else if (quantityInBasket > needInCupboard.get().getQuantity()){
                userService.addToBasket(userId, needIdInBasket, needInCupboard.get().getQuantity());
            }
        }
        return userService.getById(userId).orElseThrow().getBasket().getBasketNeeds();
    }

    /**
     * Checks out the user's basket by funding the items in the basket and clearing the basket if successful.
     * @param userId | The ID of the user whose basket is being checked out
     * @return | true if the checkout was successful, false otherwise
     */
    public boolean checkout(long userId, boolean anonymous){
        Optional<User> user = userService.getById(userId);
        if (user.isEmpty()) {
            return false;
        }
        Map<Long, Long> items = user.get().getBasket().getBasketNeeds();
        if (items.isEmpty()) {
            return false;
        }
        if (!needService.fund(userId, anonymous, items)) {
            return false;
        }
        userService.clearBasket(userId);
        return true;
    }
}
