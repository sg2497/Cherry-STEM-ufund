
package com.ufund.api.ufundapi.entity;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

@Tag("Entity")
public class AlertTests {

    @Test
    public void constructor_success() {
        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Price changed", 1L, 4
        );

        assertEquals(Alert.NeedStatus.PRICE_CHANGE, alert.getAlertStatus());
        assertEquals("Price changed", alert.getMessage());
        assertEquals(1L, alert.getId());
        assertEquals(4, alert.getSubscribers());
        assertEquals(0, alert.seenUserCounts());
    }

    @Test
    public void setAlertStatus_success() {
        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Test", 1L, 4
        );

        alert.setAlertStatus(Alert.NeedStatus.FULFILLED);

        assertEquals(Alert.NeedStatus.FULFILLED, alert.getAlertStatus());
    }

    @Test
    public void setMessage_success() {
        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Old message", 1L, 4
        );

        alert.setMessage("New message");

        assertEquals("New message", alert.getMessage());
    }

    @Test
    public void addUser_success() {
        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Test", 1L, 4
        );

        boolean result = alert.addUser(10L);

        assertTrue(result);
        assertEquals(1, alert.seenUserCounts());
    }

    @Test
    public void addUser_duplicate_success() {
        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Test", 1L, 4
        );

        alert.addUser(10L);
        boolean result = alert.addUser(10L);

        assertFalse(result);
        assertEquals(1, alert.seenUserCounts());
    }

    @Test
    public void addUser_multiple_success() {
        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Test", 1L, 4
        );

        alert.addUser(10L);
        alert.addUser(20L);
        alert.addUser(30L);

        assertEquals(3, alert.seenUserCounts());
    }

    @Test
    public void equals_sameObject_success() {
        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Test", 1L, 4
        );

        assertEquals(alert, alert);
    }

    @Test
    public void equals_sameId_success() {
        Alert alert1 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "First", 1L, 4
        );

        Alert alert2 = new Alert(
            Alert.NeedStatus.FULFILLED, "Second", 1L, 2
        );

        assertEquals(alert1, alert2);
    }

    @Test
    public void equals_differentId_success() {
        Alert alert1 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Test", 1L, 4
        );

        Alert alert2 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Test", 2L, 4
        );

        assertNotEquals(alert1, alert2);
    }

    @Test
    public void equals_differentClass_success() {
        Alert alert = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Test", 1L, 4
        );

        assertNotEquals(alert, "Not an Alert");
        assertNotEquals(alert, null);
    }

    @Test
    public void hashCode_sameId_success() {
        Alert alert1 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "First", 1L, 4
        );

        Alert alert2 = new Alert(
            Alert.NeedStatus.FULFILLED, "Second", 1L, 2
        );

        assertEquals(alert1.hashCode(), alert2.hashCode());
    }

    @Test
    public void hashCode_differentId_success() {
        Alert alert1 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Test", 1L, 4
        );

        Alert alert2 = new Alert(
            Alert.NeedStatus.PRICE_CHANGE, "Test", 2L, 4
        );

        assertNotEquals(alert1.hashCode(), alert2.hashCode());
    }
}
