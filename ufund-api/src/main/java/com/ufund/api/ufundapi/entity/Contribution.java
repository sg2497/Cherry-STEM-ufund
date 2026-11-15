package com.ufund.api.ufundapi.entity;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * 
 * Contribution made by a user
 * 
 * @author Nathan Delehanty
 */
public class Contribution {
     @JsonProperty("id")
    private final long id;

    @JsonProperty("userId")
    private final long userId;

    @JsonProperty("amount")
    private final double amount;

    @JsonProperty("anonymous")
    private final boolean anonymous;

    public Contribution(long id, long userId, double amount, boolean anonymous){
        this.id = id;
        this.userId = userId;
        this.amount = amount;
        this.anonymous = anonymous;
    }

    public long getId(){
        return id;
    }

    public long getUserId(){
        return userId;
    }

    public double getAmount(){
        return amount;
    }

    public boolean getAnonymous(){
        return anonymous;
    }
}
