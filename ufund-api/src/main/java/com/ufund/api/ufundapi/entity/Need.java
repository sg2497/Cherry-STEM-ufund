package com.ufund.api.ufundapi.entity;

import com.fasterxml.jackson.annotation.JsonProperty;


/**
 * Represents a Need in the U-Fund
 * 
 * @author Odin Whiteley
 */
public class Need {

    private static final String STRING_FORMAT = "Need [%s]";
    private static int nextId = 1;
    @JsonProperty("name")
    private String name;

    @JsonProperty("id")
    private int id;

    @JsonProperty("cost")
    private double cost;

    @JsonProperty("quantity")
    private Long quantity;

    @JsonProperty("type")
    private String type;
    
    /**
     * Creates a need with the given name, cost, and quantity
     * 
     * @param name The name of the need
     * @param cost The cost of the need
     * @param quantity The amount of the need
     */
    public Need(String name, double cost, Long quantity, String type){
        this.name=name;
        this.id = 0;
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
    public int getId(){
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
    public Long getQuantity(){
        return this.quantity;
    }
    /**
     * Sets the quantity of the need
     * 
     * @param quantity Amount to be set
     */
    public void setQuantity(Long quantity){
        this.quantity=quantity;
    }

    public String getType(){
        return this.type;
    }
    public void setType(String type){
        this.type=type;
    }
    public void setId(){
        this.id=nextId++;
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
