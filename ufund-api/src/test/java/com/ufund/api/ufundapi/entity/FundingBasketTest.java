// package com.ufund.api.ufundapi.entity;
// import org.junit.jupiter.api.Tag;
// import org.junit.jupiter.api.Test;
// import java.util.List;
// import java.util.ArrayList;

// import static org.junit.jupiter.api.Assertions.*;

// @Tag("Entity")
// public class FundingBasketTest {
    
//     @Test
//     public void constructor_empty_success(){
//         int expectedSize = 0;

//         FundingBasket basket = new FundingBasket();

//         assertEquals(expectedSize, basket.getBasketNeeds().size());
//     }

//     @Test
//     public void constructor_full_success(){
//         // List<Integer> needIds = new ArrayList<>(List.of(0,1));

//         // FundingBasket basket = new FundingBasket(needIds);

//         // assertEquals(needIds, basket.getBasketNeeds());
//     }

//     @Test
//     public void add_valid_success(){
//         FundingBasket basket = new FundingBasket();
//         basket.addNeed(0);

//         assertTrue(basket.getBasketNeeds().contains(0));
//     }

//     @Test 
//     public void add_duplicate_success(){
//         int expectedSize = 1;
//         FundingBasket basket = new FundingBasket();
//         basket.addNeed(5);
//         basket.addNeed(5);

//         assertEquals(expectedSize, basket.getBasketNeeds().size());
//     }

//     @Test
//     public void remove_success(){
//         List<Integer> needIds = new ArrayList<>(List.of(0,1,2,3));
//         FundingBasket basket = new FundingBasket(needIds);
//         basket.removeNeed(2);

//         assertFalse(basket.getBasketNeeds().contains(2));
//         assertEquals(List.of(0,1,3), basket.getBasketNeeds());
//     }

//     @Test
//     public void remove_invalid_success(){
//         List<Integer> needIds = new ArrayList<>(List.of(0,1,2,3));
//         FundingBasket basket = new FundingBasket(needIds);
//         basket.removeNeed(5);

//         assertEquals(List.of(0,1,2,3), basket.getBasketNeeds());
//     }
// }
