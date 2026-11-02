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

    @JsonProperty("currentQuantity")
    private long currentQuantity;

    @JsonProperty("subscribers")
    private int subscribers;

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
        this.currentQuantity = 0L;
        this.subscribers = 0;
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

    /**
     * Retrieves the current quantity of the need
     * 
     * @return The current quantity of the need
     */
    public long getcurrentQuantity(){
        return this.currentQuantity;
    }
    /**
     * ADDS to the current quantity of the need
     * 
     * @param quantity Amount to be added
     */
    public void addcurrentQuantity(long quantity){
        this.currentQuantity +=quantity;
    }

    /**
     * sets to the current quantity of the need
     * 
     * @param quantity Amount to be added
     */
    public void setcurrentQuantity(long quantity){
        this.currentQuantity =quantity;
    }
    /**
     * subtracts from the current quantity of the need
     * 
     * @param quantity Amount to be added
     */
    public void subtractcurrentQuantity(long quantity){
        this.currentQuantity +=quantity;
    }
    /**
     * Retrieves the no of subscribers to the need
     * 
     * @return The subscribers to the need
     */
    public int getSubscribers(){
        return this.subscribers;
    }
    /**
     * increments no. of subcribers to the need
     * 
     */
    public void incrementSubscribers(){
        this.subscribers++;
    }

    /**
     * decrements no. of subcribers to the need
     * 
     */
    public void decrementSubscribers(){
        this.subscribers--;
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
