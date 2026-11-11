package com.ufund.api.ufundapi.entity;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class AlertTable{
    private HashMap<Long,Set<Alert>> alerts;
    private static long ID = 1L;

    public AlertTable(){
        this.alerts = new HashMap();
    }

    public AlertTable(HashMap<Long,Set<Alert>> Alerts){
        this.alerts = Alerts;
    }

    public Map<Long,Set<Alert>> getMap(){
        return Map.copyOf(alerts);
    }

    public void addAlert(long needId,Alert newAlert){
        alerts.computeIfAbsent(needId, k -> new HashSet<>()).add(newAlert);
    }

    public Set<Alert> getAlerts(Long Id){
        return alerts.get(Id);
    }

    public void removeAlerts(long Id){
        alerts.remove(Id);
    }
    
     public void clear(){
        alerts.clear();
    }
    
    public long nextId(){
        return ID++;
    }

}