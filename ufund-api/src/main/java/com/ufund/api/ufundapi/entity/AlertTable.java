package com.ufund.api.ufundapi.entity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;

public class AlertTable{
    private HashMap<Long,Set<Alert>> alerts;

    public AlertTable(){
        alerts = new HashMap();
    }

    public void addAlert(long needId,Alert newAlert){
        alerts.put(needId, newAlert);
    }

    public Set<Alert> getAlert(Long Id){
        return alerts.get(Id).;
    }

    public void removeAlert(long Id){
        alerts.remove(Id);
    }

     public void clear(){
        alerts.clear();
    }

}