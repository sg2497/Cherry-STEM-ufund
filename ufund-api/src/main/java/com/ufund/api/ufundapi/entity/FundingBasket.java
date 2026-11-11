package com.ufund.api.ufundapi.entity;
import java.util.HashMap;
import java.util.Map;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * Represents a funding basket
 * 
 * @author Nathan Delehanty
 */
public class FundingBasket{

    @JsonProperty("needs")
    private HashMap<Long, Long> needs;



    /**
     * Creates a FundingBasket with no needId stored in needIds list
     */
    public FundingBasket(){
        needs = new HashMap<>();
    }

    /**
     * Creates a FundingBasket with needIds copied and stored in needIds list
     * @param needIds
     */
    public FundingBasket(HashMap<Long, Long> needs){
        // Makes copy of needIds to ensure no unwanted altering
        this.needs = new HashMap<>();
        for(long needId : needs.keySet()){
            this.needs.put(needId, needs.get(needId));
        }
    }

    /**
        Gets the need ids stored in funding basket

        @return needIds the ids that relate to needs
    */
    @JsonIgnore
    public Map<Long, Long> getBasketNeeds(){
        return Map.copyOf(needs);
    }

    /**
     * Adds reference to need to funding basket
     * 
     * @param needId needId to add
     */
    public void addNeed(long needId, long quantity){
        long newAmount = quantity;
        if (this.needs.containsKey(needId)){
            long currentAmount = this.needs.get(needId);
            newAmount = currentAmount + quantity;
        } 
        needs.put(needId, newAmount);
    }

    /**
     * Removes needId from funding basket
     * 
     * @param needId needId to remove
     */
    public void removeNeed(long needId){
        needs.remove(needId);
    }

    public void clear(){
        needs.clear();
    }
}