package com.ufund.api.ufundapi.entity;
import java.util.HashSet;
import java.util.Set;

public class Alert{
    private NeedStatus alertStatus;
    private String message;
    private Long id;
    private int subscribers;
    private Set<Long> userIds;

    public enum NeedStatus {
        PRICE_CHANGE,
        QUANTITY_CHANGE,
        FULFILLED,
        SURPLUS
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

    public void setNeedId(Long Id){
        this.id = Id;
    }

    public boolean addUser(long userid){
       return  this.userIds.add(userid);
    }

    public int seenUserCounts(){
        return this.userIds.size();
    }
    
    @Override
    public int hashCode(){
        long l = this.id;
        int i = (int) l;
        return i;
    }

    @Override
    public boolean equals(Object other){
        if ((other instanceof Alert)){
            return false;
        }
        Alert newAlert = new (Alert) other;

        if (this.id == newAlert.id){
            return true;
        }
        return false;
    }
}