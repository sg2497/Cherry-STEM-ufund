package com.ufund.api.ufundapi.service;
import org.springframework.stereotype.Service;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.User;
import java.util.Optional;
import java.util.Map;

/**
 * Service class for managing baskets in the application.
 * Handles logic between the funding basket and NeedsCupboard
 */
@Service
public class BasketService {
    private final UserService userService;
    private final NeedService needService;

    // Initializes BasketService with a given UserService and NeedService
    public BasketService(UserService userService, NeedService needService) {
        this.userService = userService;
        this.needService = needService;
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
        Optional<Need> need = needService.getById(needId);
        if (need.isEmpty()) {
            return Condition.NEED_NOT_FOUND;
        }
        if (quantity <= 0 || quantity > need.get().getQuantity()) {
            return Condition.QUANTITY_ERROR;
        }
        userService.addToBasket(user.get().getUsername(), need.get().getId(), quantity);
        return Condition.CLEAR; 
    }

    /**
     * Removes a need from the helper's basket
     * @param userId | The ID of the user whose basket is being modified
     * @param needId | The ID of the need to be removed from the basket
     * @return | Condition indicating the result of the operation (CLEAR, NEED_NOT_FOUND, USER_NOT_FOUND)
     */
    public void removeItemFromBasket(long userId, long needId) {
        Optional<User> user = userService.getById(userId);
        Optional<Need> need = needService.getById(needId);
        userService.removeFromBasket(user.get().getUsername(), need.get().getId());
        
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
            Optional<Need> needInCupboard = needService.getById(needIdInBasket);

            if (needInCupboard.isEmpty()) {
                userService.removeFromBasket(userService.getById(userId).orElseThrow().getUsername(), needIdInBasket);
            }
            else if (quantityInBasket > needInCupboard.get().getQuantity()){
                userService.addToBasket(userService.getById(userId).orElseThrow().getUsername(), needIdInBasket, needInCupboard.get().getQuantity());
            }
        }
        return userService.getById(userId).orElseThrow().getBasket().getBasketNeeds();
    }

    public boolean checkout(long userId){
        Optional<User> user = userService.getById(userId);
        if (user.isEmpty()) {
            return false;
        }
        Map<Long, Long> items = user.get().getBasket().getBasketNeeds();
        if (items.isEmpty()) {
            return false;
        }
        if (!needService.fund(items)) {
            return false;
        }
        userService.clearBasket(user.get().getUsername());
        return true;
    }
}
