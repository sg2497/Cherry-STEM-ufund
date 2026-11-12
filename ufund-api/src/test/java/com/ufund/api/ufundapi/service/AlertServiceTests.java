
package com.ufund.api.ufundapi.service;

import com.ufund.api.ufundapi.entity.Alert.NeedStatus;
import com.ufund.api.ufundapi.entity.Need;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@Tag("Service")
public class AlertServiceTests {

    @Test
    public void addAlert_success() {
        AlertService service = new AlertService();

        Need need = mock(Need.class);
        when(need.getId()).thenReturn(10L);
        when(need.getSubscribers()).thenReturn(2);

        service.addAlert(
            need,
            NeedStatus.PRICE_CHANGE,
            "Price changed"
        );

        List<String> messages =
            service.getMessages(Map.of(10L, 1L), 101L);

        assertEquals(1, messages.size());
        assertEquals("Price changed", messages.get(0));
    }

    @Test
    public void getMessages_noAlerts_success() {
        AlertService service = new AlertService();

        List<String> messages =
            service.getMessages(Map.of(10L, 1L), 101L);

        assertTrue(messages.isEmpty());
    }

    @Test
    public void getMessages_emptyBasket_success() {
        AlertService service = new AlertService();

        List<String> messages =
            service.getMessages(Map.of(), 101L);

        assertTrue(messages.isEmpty());
    }

    @Test
    public void getMessages_duplicateRead_success() {
        AlertService service = new AlertService();

        Need need = mock(Need.class);
        when(need.getId()).thenReturn(10L);
        when(need.getSubscribers()).thenReturn(2);

        service.addAlert(
            need,
            NeedStatus.PRICE_CHANGE,
            "Price changed"
        );

        List<String> firstRead =
            service.getMessages(Map.of(10L, 1L), 101L);

        List<String> secondRead =
            service.getMessages(Map.of(10L, 1L), 101L);

        assertEquals(1, firstRead.size());
        assertTrue(secondRead.isEmpty());
    }

    @Test
    public void getMessages_allSubscribers_success() {
        AlertService service = new AlertService();

        Need need = mock(Need.class);
        when(need.getId()).thenReturn(10L);
        when(need.getSubscribers()).thenReturn(2);

        service.addAlert(
            need,
            NeedStatus.FULFILLED,
            "Need fulfilled"
        );

        // First subscriber
        List<String> first =
            service.getMessages(Map.of(10L, 1L), 101L);

        // Second subscriber
        List<String> second =
            service.getMessages(Map.of(10L, 1L), 102L);

        // Alert should have been removed
        List<String> third =
            service.getMessages(Map.of(10L, 1L), 103L);

        assertEquals(List.of("Need fulfilled"), first);
        assertEquals(List.of("Need fulfilled"), second);
        assertTrue(third.isEmpty());
    }

    @Test
    public void getMessages_multipleAlerts_success() {
        AlertService service = new AlertService();

        Need need = mock(Need.class);
        when(need.getId()).thenReturn(10L);
        when(need.getSubscribers()).thenReturn(3);

        service.addAlert(
            need,
            NeedStatus.PRICE_CHANGE,
            "Price changed"
        );

        service.addAlert(
            need,
            NeedStatus.QUANTITY_CHANGE,
            "Quantity changed"
        );

        List<String> messages =
            service.getMessages(Map.of(10L, 1L), 101L);

        assertEquals(2, messages.size());
        assertTrue(messages.contains("Price changed"));
        assertTrue(messages.contains("Quantity changed"));
    }

    @Test
    public void getMessages_multipleNeeds_success() {
        AlertService service = new AlertService();

        Need need1 = mock(Need.class);
        when(need1.getId()).thenReturn(10L);
        when(need1.getSubscribers()).thenReturn(2);

        Need need2 = mock(Need.class);
        when(need2.getId()).thenReturn(20L);
        when(need2.getSubscribers()).thenReturn(2);

        service.addAlert(
            need1,
            NeedStatus.PRICE_CHANGE,
            "Need 1 changed"
        );

        service.addAlert(
            need2,
            NeedStatus.FULFILLED,
            "Need 2 fulfilled"
        );

        List<String> messages =
            service.getMessages(
                Map.of(10L, 1L, 20L, 1L),
                101L
            );

        assertEquals(2, messages.size());
        assertTrue(messages.contains("Need 1 changed"));
        assertTrue(messages.contains("Need 2 fulfilled"));
    }

    @Test
    public void getMessages_unsubscribedNeed_success() {
        AlertService service = new AlertService();

        Need need = mock(Need.class);
        when(need.getId()).thenReturn(10L);
        when(need.getSubscribers()).thenReturn(2);

        service.addAlert(
            need,
            NeedStatus.PRICE_CHANGE,
            "Price changed"
        );

        // Basket does not contain Need 10
        List<String> messages =
            service.getMessages(Map.of(20L, 1L), 101L);

        assertTrue(messages.isEmpty());
    }

    @Test
    public void removeAlerts_success() {
        AlertService service = new AlertService();

        Need need = mock(Need.class);
        when(need.getId()).thenReturn(10L);
        when(need.getSubscribers()).thenReturn(2);

        service.addAlert(
            need,
            NeedStatus.PRICE_CHANGE,
            "Price changed"
        );

        service.removeAlerts(10L);

        List<String> messages =
            service.getMessages(Map.of(10L, 1L), 101L);

        assertTrue(messages.isEmpty());
    }

    @Test
    public void removeAlerts_invalid_success() {
        AlertService service = new AlertService();

        Need need = mock(Need.class);
        when(need.getId()).thenReturn(10L);
        when(need.getSubscribers()).thenReturn(2);

        service.addAlert(
            need,
            NeedStatus.PRICE_CHANGE,
            "Price changed"
        );

        service.removeAlerts(999L);

        List<String> messages =
            service.getMessages(Map.of(10L, 1L), 101L);

        assertEquals(List.of("Price changed"), messages);
    }
}
