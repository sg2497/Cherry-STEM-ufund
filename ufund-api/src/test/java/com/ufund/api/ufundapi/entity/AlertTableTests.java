package com.ufund.api.ufundapi.entity;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.ArrayList;
import java.util.HashMap;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The unit test space for the FundingBasket class
 *
 * @author Cameron Mock
 */
@Tag("Entity")
public class AlertTableTests {
    
    @Test
    public void constructor_empty_success(){
        int expectedSize = 0;

        AlertTable table = new AlertTable();

        assertEquals(expectedSize, table.getMap().size());
    }

    @Test
    public void constructor_full_success(){
        HashMap<Long,Set<Alert>> Table = new HashMap<>();
        Set<Alert> Set1 = new Set<>();
        Set<Alert> Set2 = new Set<>();

        Alert alert1 = new Alert(Alert.PRICE_CHANGE,"hi",1L,4);
        Alert alert2 = new Alert(Alert.PRICE_CHANGE,"bye",2L,4);

        Set1.add(alerts1);
        Set2.add(alerts2);

        Table.put(0L,Set1);
        Table.put(1L,Set2);

        FundingBasket basket = new AlertTable(Table);

        assertEquals(Table, basket.getMap());
    }

    @Test
    public void add_valid_success(){
        FundingBasket basket = new FundingBasket();
        basket.addNeed(0, 10);

        assertTrue(basket.getBasketNeeds().containsKey(0L));
    }

    @Test 
    public void add_duplicate_success(){
        int expectedSize = 1;
        FundingBasket basket = new FundingBasket();
        basket.addNeed(5, 10);
        basket.addNeed(5, 10);

        assertEquals(expectedSize, basket.getBasketNeeds().size());
    }

    @Test
    public void remove_success(){
        HashMap<Long, Long> needIds = new HashMap<>();
        needIds.put(0L, 0L);
        needIds.put(1L, 1L);
        needIds.put(2L, 2L);
        needIds.put(3L, 3L);
        FundingBasket basket = new FundingBasket(needIds);
        basket.removeNeed(2);

        assertFalse(basket.getBasketNeeds().containsKey(2L));
        HashMap<Long, Long> expected = new HashMap<>();
        expected.put(0L, 0L);
        expected.put(1L, 1L);
        expected.put(3L, 3L);
        assertEquals(expected, basket.getBasketNeeds());
    }

    @Test
    public void remove_invalid_success(){
        HashMap<Long, Long> needIds = new HashMap<>();
        needIds.put(0L, 0L);
        needIds.put(1L, 1L);
        needIds.put(2L, 2L);
        needIds.put(3L, 3L);
        FundingBasket basket = new FundingBasket(needIds);
        basket.removeNeed(5);

        assertEquals(needIds, basket.getBasketNeeds());
    }

    @Test 
    public void clear_success(){
        HashMap<Long, Long> needIds = new HashMap<>();
        needIds.put(0L, 0L);
        needIds.put(1L, 1L);
        needIds.put(2L, 2L);
        FundingBasket basket = new FundingBasket(needIds);
        basket.clear();

        assertEquals(0, basket.getBasketNeeds().size());
    }
}