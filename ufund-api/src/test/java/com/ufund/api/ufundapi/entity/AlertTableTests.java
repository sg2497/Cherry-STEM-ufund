
package com.ufund.api.ufundapi.entity;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Entity")
public class AlertTableTests {

    @Test
    public void constructor_empty_success() {
        AlertTable table = new AlertTable();

        assertEquals(0, table.getMap().size());
    }

    @Test
    public void constructor_full_success() {
        HashMap<Long, Set<Alert>> alerts = new HashMap<>();

        Set<Alert> set1 = new HashSet<>();
        Set<Alert> set2 = new HashSet<>();

        Alert alert1 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "hi", 1L, 4
        );

        Alert alert2 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "bye", 2L, 4
        );

        set1.add(alert1);
        set2.add(alert2);

        alerts.put(0L, set1);
        alerts.put(1L, set2);

        AlertTable table = new AlertTable(alerts);

        assertEquals(alerts, table.getMap());
        assertEquals(2, table.getMap().size());
    }

    @Test
    public void add_valid_success() {
        AlertTable table = new AlertTable();

        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Price changed", 1L, 4
        );

        table.addAlert(10L, alert);

        assertTrue(table.getMap().containsKey(10L));
        assertTrue(table.getAlerts(10L).contains(alert));
    }

    @Test
    public void add_multiple_alerts_same_need_success() {
        AlertTable table = new AlertTable();

        Alert alert1 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "First alert", 1L, 4
        );

        Alert alert2 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Second alert", 2L, 4
        );

        table.addAlert(10L, alert1);
        table.addAlert(10L, alert2);

        assertEquals(2, table.getAlerts(10L).size());
        assertTrue(table.getAlerts(10L).contains(alert1));
        assertTrue(table.getAlerts(10L).contains(alert2));
    }

    @Test
    public void add_duplicate_success() {
        AlertTable table = new AlertTable();

        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Price changed", 1L, 4
        );

        table.addAlert(10L, alert);
        table.addAlert(10L, alert);

        assertEquals(1, table.getAlerts(10L).size());
    }

    @Test
    public void getAlerts_success() {
        AlertTable table = new AlertTable();

        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Price changed", 1L, 4
        );

        table.addAlert(10L, alert);

        Set<Alert> result = table.getAlerts(10L);

        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(alert));
    }

    @Test
    public void getAlerts_invalid_success() {
        AlertTable table = new AlertTable();

        assertNull(table.getAlerts(999L));
    }

    @Test
    public void remove_success() {
        AlertTable table = new AlertTable();

        Alert alert1 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "First", 1L, 4
        );

        Alert alert2 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Second", 2L, 4
        );

        table.addAlert(10L, alert1);
        table.addAlert(20L, alert2);

        table.removeAlerts(10L);

        assertFalse(table.getMap().containsKey(10L));
        assertTrue(table.getMap().containsKey(20L));
    }

    @Test
    public void remove_invalid_success() {
        AlertTable table = new AlertTable();

        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "First", 1L, 4
        );

        table.addAlert(10L, alert);

        table.removeAlerts(999L);

        assertEquals(1, table.getMap().size());
        assertTrue(table.getAlerts(10L).contains(alert));
    }

    @Test
    public void clear_success() {
        AlertTable table = new AlertTable();

        Alert alert1 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "First", 1L, 4
        );

        Alert alert2 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Second", 2L, 4
        );

        table.addAlert(10L, alert1);
        table.addAlert(20L, alert2);

        table.clear();

        assertEquals(0, table.getMap().size());
        assertNull(table.getAlerts(10L));
        assertNull(table.getAlerts(20L));
    }

    @Test
    public void nextId_success() {
        AlertTable table = new AlertTable();

        long firstId = table.nextId();
        long secondId = table.nextId();

        assertEquals(firstId + 1, secondId);
    }
}
