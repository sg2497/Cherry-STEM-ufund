package com.ufund.api.ufundapi.service;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import com.ufund.api.ufundapi.entity.Alert;
import com.ufund.api.ufundapi.entity.Alert.NeedStatus;
import com.ufund.api.ufundapi.entity.AlertTable;
import com.ufund.api.ufundapi.entity.Need;
import com.ufund.api.ufundapi.entity.FundingBasket;


@Service
public class AlertService {

    private AlertTable alertTable;

    public AlertService() {
        this.alertTable = new AlertTable();
    }

    public void addAlert(Need need,NeedStatus status){
        Long id = need.getId();
        Alert newAlert = new Alert(status,null,id,need.getSubscribers());
        alertTable.addAlert(id,newAlert);
    }

    public List<String> getMessages(FundingBasket fundingBasket){
        Map<Long,Long> map = fundingBasket.
        List<String> msgs = new ArrayList<String>(); 

    }


}