package com.ufund.api.ufundapi.entity;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * Represents a Need in the U-Fund
 * 
 * @author Odin Whiteley
 */
public class Need {

    private static final String STRING_FORMAT = "Need [%s]";
    @JsonProperty("name")
    private String name;

    @JsonProperty("id")
    private final long id;

    @JsonProperty("cost")
    private double cost;

    @JsonProperty("quantity")
    private long quantity;

    @JsonProperty("type")
    private String type;
    
    /**
     * Creates a need with the given name, cost, and quantity
     * 
     * @param name The name of the need
     * @param cost The cost of the need
     * @param quantity The amount of the need
     * @param type The type of the need
     * @param id The ID of the need
     */
    public Need(String name, double cost, long quantity, String type, long id){
        this.name=name;
        this.id = id;
        this.cost=cost;
        this.quantity=quantity;
        this.type=type;
    }


    /**
     * Retrieves the name of the need
     * 
     * @return The name of the need
     */
    public String getName(){
        return this.name;
    }
    /**
     * Retrieves the id of the need
     * 
     * @return The id of the need
     */
    public long getId(){
        return this.id;
    }
    /**
     * Sets the name of the need
     * 
     * @param name Name to be set
     */
    public void setName(String name){
        this.name=name;
    }

    /**
     * Retrieves the cost of the need
     * 
     * @return The cost of the need
     */
    public double getCost(){
        return this.cost;
    }
    /**
     * Sets the cost of the need
     * 
     * @param cost Cost to be set
     */
    public void setCost(double cost){
        this.cost=cost;
    }  

    /**
     * Retrieves the quantity of the need
     * 
     * @return The quantity of the need
     */
    public long getQuantity(){
        return this.quantity;
    }
    /**
     * Sets the quantity of the need
     * 
     * @param quantity Amount to be set
     */
    public void setQuantity(long quantity){
        this.quantity=quantity;
    }

    public String getType(){
        return this.type;
    }
    public void setType(String type){
        this.type=type;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean equals(Object obj){
        if (obj instanceof Need need){
            return name.equals(need.name);
        }
        return false;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public int hashCode(){
        return name.hashCode();
    }

    /** 
     * {@inheritDoc}
     */
    @Override
    public String toString(){
        return String.format(STRING_FORMAT, name);
    }
}
