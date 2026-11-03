package com.ufund.api.ufundapi.entity;
import java.util.HashSet;
import java.util.Set;

public class Alert{
    private NeedStatus alertStatus;
    private String message;
    private Long needId;
    private int subscribers;
    private Set<Long> userIds;

    public enum NeedStatus {
        PRICE_CHANGE,
        QUANTITY_CHANGE,
        FULFILLED,
        SURPLUS
    }

    public Alert(NeedStatus alertStatus, String message, Long needId, int subscribers){
        this.alertStatus = alertStatus;
        this.message = message;
        this.needId = needId;
        this.subscribers = subscribers;
        this.userIds = new HashSet<>();
    }

    public NeedStatus getAlertStatus(){
        return this.alertStatus;
    }

    public String getMessage(){
        return this.message;
    }

    public Long getNeedId(){
        return this.needId;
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

    public void setNeedId(Long newId){
        this.needId = newId;
    }

    public void addUser(long userid){
        this.userIds.add(userid);
    }

    public int seenUserCounts(){
        return this.userIds.size();
    }

    

}