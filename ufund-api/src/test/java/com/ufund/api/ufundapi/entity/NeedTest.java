package com.ufund.api.ufundapi.entity;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.ArrayList;


import static org.junit.jupiter.api.Assertions.*;

@Tag("Entity_Need")
public class NeedTest {

    @Test
    public void constructor_success() {
        String Needname = "Humans";
        double cost = 20.00;
        long quantity = 80L;
        String type = "labour";
        long id = 1L;

        Need Need = new Need(Needname, cost, quantity, type,id);

        assertEquals(Needname, Need.getName());
        assertEquals(cost, Need.getCost());
    }

    @Test
    public void constructor_uniqueIds_success() {
        Need Need1 = new Need("Human1", 30, 40L, "labour",1L);
        Need Need2 = new Need("Human2", 40, 40L, "labour",2L);

        assertNotEquals(Need1.getId(), Need2.getId());
    }

    @Test
    public void getId_success() {
        Need Need = new Need("H1", 30, 40L, "labour",1L);

        assertTrue(Need.getId() >= 0);
    }

    @Test
    public void getName_success() {
        Need need = new Need("Cat", 30, 40L, "Toy",1L);

        assertEquals("Cat", need.getName());
    }

    @Test
    public void getCost_success() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);

        assertEquals(30.00, Need.getCost());
    }

    @Test
    public void getQuantity_success() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);

        assertEquals(40L, Need.getQuantity());
    }

    @Test
    public void getType_success() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);

        assertEquals("Books", Need.getType());
    }



    @Test
    public void setName_success() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);
        Need.setName("RS Aggarwal");

        assertEquals("RS Aggarwal", Need.getName());
    }

    @Test
    public void setCost_success() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);
        Need.setCost(60.00);

        assertEquals(60.00, Need.getCost());
    }

    @Test
    public void setQuantity_success() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);
        Need.setQuantity(50L);

        assertEquals(50L, Need.getQuantity());
    }

    @Test
    public void setType_success() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);
        Need.setType("Course book");

        assertEquals("Course book", Need.getType());
    }

    @Test
    public void equals_sameObject_success() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);

        assertEquals(Need, Need);
    }

    @Test
    public void equals_null_false() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);

        assertNotEquals(Need, null);
    }

    @Test
    public void equals_differentClass_false() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);

        assertNotEquals(Need, "Book");
    }

    @Test
    public void equals_differentNeedname_false() {
        Need Need1 = new Need("Black_Book", 30.00, 40L, "Books",1L);
        Need Need2 = new Need("Blue_Book", 50.00, 40L, "Books",2L);

        assertNotEquals(Need1, Need2);
    }

    @Test
    public void equals_differentId_false() {

        Need Need1 = new Need("Black_Book", 30.00, 40L, "Books",1L);
        Need Need2 = new Need("Blue_Book", 50.00, 60L, "Books",2L);

        assertNotEquals(Need1, Need2);
    }

    @Test
    public void hashCode_sameObject_success() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);
        int expectedHashCode = Need.hashCode();

        assertEquals(expectedHashCode, Need.hashCode());
    }

    @Test
    public void toString_success() {
        Need Need = new Need("Black_Book", 30.00, 40L, "Books",1L);

        assertEquals("Need [Black_Book]", Need.toString());
    }
}
