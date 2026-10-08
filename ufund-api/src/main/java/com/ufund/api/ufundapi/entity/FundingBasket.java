package com.ufund.api.ufundapi.entity;
import java.util.ArrayList;
import java.util.List;

/**
 * Represents a funding basket
 * 
 * @author Nathan Delehanty
 */
public class FundingBasket{

    private List<Integer> needIds;
    private int ownerId;

    public FundingBasket(int id){
        ownerId = id;
        needIds = new ArrayList<>();
    }

    public int getOwnerId(){
        return ownerId;
    }

    public List<Integer> getBasketNeeds(){
        return needIds;
    }

    public void addNeed(int needId){
        if(!needIds.contains(needId)){
            needIds.add(needId);
        }
    }

    public void removeNeed(int needId){
        needIds.remove(Integer.valueOf(needId));
    }
}