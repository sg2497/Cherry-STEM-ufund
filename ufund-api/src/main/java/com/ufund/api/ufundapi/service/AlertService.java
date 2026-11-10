package com.ufund.api.ufundapi.service;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.springframework.stereotype.Service;

import com.ufund.api.ufundapi.entity.Alert;
import com.ufund.api.ufundapi.entity.Alert.NeedStatus;
import com.ufund.api.ufundapi.entity.AlertTable;
import com.ufund.api.ufundapi.entity.Need;



@Service
public class AlertService {
    
    private final Object lock = new Object();
    private AlertTable alertTable;
    private final NeedService needService;

    public AlertService(NeedService needService) {
        this.alertTable = new AlertTable();
        this.needService = needService;
    }

    public void addAlert(Need need,NeedStatus status){
        synchronized (lock) {
        Long needId = need.getId();
        Long id = alertTable.nextId();
        Alert newAlert = new Alert(status,null,id,need.getSubscribers());
        alertTable.addAlert(needId,newAlert);
        }
    }

    public List<String> getMessages(Map<Long,Long> map,long userid){
        List<Long> keys = new ArrayList<>(map.keySet());
        List<String> msgs = new ArrayList<String>(); 

        synchronized (lock) {
        Set<Alert> eachAlertSet;
        for (long id : keys){
            eachAlertSet = alertTable.getAlerts(id);
            if (eachAlertSet == null) {
                continue;
            }
            Iterator<Alert> iterator = eachAlertSet.iterator();
            while (iterator.hasNext()) {
                Alert newAlert = iterator.next();
                if (!newAlert.addUser(userid)){
                        continue;
                    }else{
                        msgs.add(newAlert.getMessage());
                    }
                if (newAlert.seenUserCounts() == newAlert.getSubscribers()) {
                     iterator.remove();
                }
            }
        }
        
        return msgs;
        }
    }

    public void removeAlerts(long needID){
        synchronized (lock) {
        alertTable.removeAlerts(needID);
        }
    }

    


}