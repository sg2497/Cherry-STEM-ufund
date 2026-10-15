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

    /**
     * Creates a FundingBasket with no needId stored in needIds list
     */
    public FundingBasket(){
        needIds = new ArrayList<>();
    }

    /**
     * Creates a FundingBasket with needIds copied and stored in needIds list
     * @param needIds
     */
    public FundingBasket(List<Integer> needIds){
        // Makes copy of needIds to ensure no unwanted altering
        this.needIds = new ArrayList<>(needIds); 
    }

    /**
        Gets the need ids stored in funding basket

        @return needIds the ids that relate to needs
    */
    public List<Integer> getBasketNeeds(){
        return needIds;
    }

    /**
     * Adds reference to need to arraylist
     * 
     * @param needId needId to add
     */
    public void addNeed(int needId){
        if(!needIds.contains(needId)){
            needIds.add(needId);
        }
    }

    /**
     * Removes needId from list
     * 
     * @param needId needId to remove
     */
    public void removeNeed(int needId){
        needIds.remove(Integer.valueOf(needId));
    }
}