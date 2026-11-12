package com.ufund.api.ufundapi.entity;
import java.util.HashSet;
import java.util.Set;

public class Alert{
    private NeedStatus alertStatus;
    private String message;
    private final Long id;
    private int subscribers;
    private Set<Long> userIds;

    public enum NeedStatus {
        PRICE_CHANGE,
        QUANTITY_CHANGE,
        FULFILLED,
        SURPLUS,
        DELETED
    }

    public Alert(NeedStatus alertStatus, String message, Long Id, int subscribers){
        this.alertStatus = alertStatus;
        this.message = message;
        this.id = Id;
        this.subscribers = subscribers;
        this.userIds = new HashSet<>();
    }

    public NeedStatus getAlertStatus(){
        return this.alertStatus;
    }

    public String getMessage(){
        return this.message;
    }

    public Long getId(){
        return this.id;
    }

    public int getSubscribers(){
        return this.subscribers;
    }

    public void setAlertStatus(NeedStatus newStatus){
        this.alertStatus = newStatus;
    }

    public void setMessage(String newMessage){
        this.message = newMessage;
    }

    public boolean addUser(long userid){
       return  this.userIds.add(userid);
    }

    public int seenUserCounts(){
        return this.userIds.size();
    }
    
    @Override
    public int hashCode() {
        return Long.hashCode(id);
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) {
            return true;
        }

        if (!(other instanceof Alert alert)) {
            return false;
        }

        return this.id.equals(alert.id);
    }
}