package com.ufund.api.ufundapi.entity;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;   

/**
 * Represents a user in the uFund.
 * @author Cameron Mock
 */

public class User {

    private static final String STRING_FORMAT = "User [%s]";
   
    @JsonProperty("username")
    private String username;

    @JsonProperty("id")
    private final long id;

    @JsonProperty("role")
    private Role role;

    @JsonProperty("basket")
    private FundingBasket basket;

    /**
     * Constructs a new User with the specified username, new ID, and role.
     * @param username the username of the user
     * @param id the ID of the user
     * @param role the role of the user
     */
    public User(String username, long id, Role role) {
        this.username = username;
        this.id = id;
        this.role = role;

        if(role.equals(Role.HELPER)){
            this.basket = new FundingBasket();
        }
        else{
            this.basket = null;
        }
    }

    /**
     * Returns the ID of the user.
     * @return id of the user
     */
    public long getId() {
        return id;
    }

    /**
     * Returns the username of the user.
     * @return the username of the user
     */
    public String getUsername() {
        return username;
    }

    /**
     * Returns the role of the user.
     * @return the role of the user
     */
    public Role getRole(){
        return role;
    }

    /**
     * Sets the username of the user.
     * @param username of the user
     */
    public void setUsername(String username) {
        this.username = username;
    }

    public FundingBasket getBasket() {
        return basket;
    }

    // public boolean addToBasket(Need need){
    //     if (role.equals(Role.MANAGER)){
    //         return false;
    //     }
    //     this.basket.addNeed(need.getId(), need.getQuantity());
    //     return true;
    // }
    
    // public boolean removeFromBasket(Need need){
    //     if (role.equals(Role.MANAGER)){
    //         return false;
    //     }
    //     this.basket.removeNeed(need.getId());
    //     return true;
    // }

    /** 
     * {@inheritDoc}
     */
    @Override 
    public boolean equals(Object obj){
        if (this == obj){
            return true;
        }
        if (obj == null || getClass() != obj.getClass()){
            return false;
        }
        User user = (User) obj;
        return id == user.id && username.equals(user.username);
    }
    
    /**
     * @inheritDoc
     */
    @Override 
    public int hashCode(){
        return Objects.hash(id, username);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String toString() {
        return String.format(STRING_FORMAT, username);
    }

}
