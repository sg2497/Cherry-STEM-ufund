package com.ufund.api.ufundapi.entity;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * The unit test suite for the Contribution class
 *
 * @author Nathan Delehanty
 */
@Tag("Entity")
public class ContributionTest {

    @Test
    public void constructor_success() {
        // Setup
        long id = 1L;
        long userId = 10L;
        double amount = 50.0;

        // Invoke
        Contribution contribution = new Contribution(id, userId, amount, false);

        // Analyze
        assertEquals(id, contribution.getId());
        assertEquals(userId, contribution.getUserId());
        assertEquals(amount, contribution.getAmount(), 0.001);
        assertFalse(contribution.getAnonymous());
    }

    @Test
    public void getId_success() {
        // Setup
        Contribution contribution = new Contribution(5L, 10L, 50.0, false);

        // Invoke
        long id = contribution.getId();

        // Analyze
        assertEquals(5L, id);
    }

    @Test
    public void getUserId_success() {
        // Setup
        Contribution contribution = new Contribution(1L, 15L, 50.0, false);

        // Invoke
        long userId = contribution.getUserId();

        // Analyze
        assertEquals(15L, userId);
    }

    @Test
    public void getAmount_success() {
        // Setup
        Contribution contribution = new Contribution(1L, 10L, 75.50, false);

        // Invoke
        double amount = contribution.getAmount();

        // Analyze
        assertEquals(75.50, amount, 0.001);
    }
    @Test
    public void getAnonymous_success() {
        // Setup
        Contribution contribution = new Contribution(1L, 10L, 50.0, true);

        // Invoke
        boolean anonymous = contribution.getAnonymous();

        // Analyze
        assertTrue(anonymous);
    }
}