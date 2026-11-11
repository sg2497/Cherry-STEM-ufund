package com.ufund.api.ufundapi.entity;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Objects;   

/**
 * Represents a user in the uFund.
 * @author Cameron Mock
 */

public class User {

    private static final String STRING_FORMAT = "User [%s]";
   
    // The email address of the user.
    @JsonProperty("email")
    private String email;

    // Indicates whether the user's email has been verified.
    @JsonProperty("emailVerified")
    private boolean emailVerified;

    // The hashed password of the user.
    @JsonProperty("passwordHash")
    private String passwordHash;

    // The username of the user.
    @JsonProperty("username")
    private String username;

    // The security question of the user.
    @JsonProperty("question")
    private Question question;

    // The hashed answer to the security question of the user.
    @JsonProperty("answerHash")
    private String answerHash;

    // The ID of the user.
    @JsonProperty("id")
    private final long id;

    // The role of the user.
    @JsonProperty("role")
    private Role role;

    // The funding basket of the user.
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

    /**
     * Returns the funding basket of the user.
     * @return the funding basket of the user
     */
    public FundingBasket getBasket() {
        return basket;
    }

    /**
     * Returns the email address of the user.
     * @return the email address of the user
     */
    public String getEmail() {
        return email;
    }

    /**
     * Sets the email address of the user.
     * @param email the email address of the user
     */
    public void setEmail(String email) {
        this.email = email;
    }

    /**
     * Returns whether the email address of the user is verified.
     * @return whether the email address of the user is verified
     */
    public boolean isEmailVerified() {
        return emailVerified;
    }

    /**
     * Sets whether the email address of the user is verified.
     * @param emailVerified whether the email address of the user is verified
     */
    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    /**
     * Returns the hashed password of the user.
     * @return the hashed password of the user
     */
    public String getPassword() {
        return passwordHash;
    }

    /**
     * Sets the hashed password of the user.
     * @param passwordHash the hashed password of the user
     */
    public void setPassword(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    /**
     * Returns the security question of the user.
     * @return the security question of the user
     */
    public Question getQuestion() {
        return question;
    }

    /**
     * Sets the security question of the user.
     * @param question the security question of the user
     */
    public void setQuestion(Question question) {
        this.question = question;
    }

    /**
     * Returns the security answer of the user.
     * @return the security answer of the user
     */
    public String getAnswer() {
        return answerHash;
    }

    /**
     * Sets the security answer of the user.
     * @param answer the security answer of the user
     */
    public void setAnswer(String answerHash) {
        this.answerHash = answerHash;
    }
    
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
