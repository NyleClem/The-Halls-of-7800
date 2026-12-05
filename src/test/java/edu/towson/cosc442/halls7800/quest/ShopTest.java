package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Armor;
import edu.towson.cosc442.halls7800.item.Identification;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.ItemGenerator;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.item.Scroll;
import edu.towson.cosc442.halls7800.item.Weapon;
import edu.towson.cosc442.halls7800.util.SplitMixRng;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ShopTest {

    @Test
    void buy_fullInventoryWithoutCompatibleStack_returnsFailureAndPreservesState() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        player.addGold(1000);
        fillWithDaggers(player, player.inventory().capacity());

        Item purchased = shop.stock().get(0);
        int goldBefore = player.gold();
        List<Item> stockBefore = List.copyOf(shop.stock());
        List<Integer> stockQuantitiesBefore = quantities(stockBefore);
        List<Item> inventoryBefore = List.copyOf(player.inventory().items());
        List<Integer> inventoryQuantitiesBefore = quantities(inventoryBefore);
        Set<Potion.Kind> knownPotionsBefore = Set.copyOf(identification.knownPotions());
        Set<Scroll.Kind> knownScrollsBefore = Set.copyOf(identification.knownScrolls());

        assertEquals(player.inventory().capacity(), player.inventory().size());
        assertFalse(player.inventory().canAdd(purchased));
        assertFalse(identification.isIdentified(purchased));

        // Act
        String result = shop.buy(0, player, identification);

        // Assert
        assertAll(
                () -> assertEquals("\"Your pack's full. Even I can't fit more in there.\"", result),
                () -> assertEquals(goldBefore, player.gold()),
                () -> assertEquals(stockBefore, List.copyOf(shop.stock())),
                () -> assertEquals(stockQuantitiesBefore, quantities(shop.stock())),
                () -> assertEquals(inventoryBefore, List.copyOf(player.inventory().items())),
                () -> assertEquals(inventoryQuantitiesBefore, quantities(player.inventory().items())),
                () -> assertEquals(knownPotionsBefore, identification.knownPotions()),
                () -> assertEquals(knownScrollsBefore, identification.knownScrolls()),
                () -> assertFalse(identification.isIdentified(purchased)));
    }

    @Test
    void buy_availableInventoryCapacity_returnsSuccessAndCompletesPurchase() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        player.addGold(1000);

        Item purchased = shop.stock().get(0);
        int price = Shop.buyPrice(purchased);
        int goldBefore = player.gold();
        List<Item> stockBefore = List.copyOf(shop.stock());
        List<Integer> stockQuantitiesBefore = quantities(stockBefore);
        List<Item> expectedStock = new ArrayList<>(stockBefore);
        expectedStock.remove(0);
        List<Integer> expectedStockQuantities = new ArrayList<>(stockQuantitiesBefore);
        expectedStockQuantities.remove(0);

        assertTrue(player.inventory().canAdd(purchased));
        assertFalse(identification.isIdentified(purchased));

        // Act
        String result = shop.buy(0, player, identification);

        // Assert
        assertAll(
                () -> assertTrue(result.startsWith("You buy ")),
                () -> assertEquals(goldBefore - price, player.gold()),
                () -> assertEquals(expectedStock, List.copyOf(shop.stock())),
                () -> assertEquals(expectedStockQuantities, quantities(shop.stock())),
                () -> assertEquals(1, player.inventory().size()),
                () -> assertSame(purchased, player.inventory().get(0)),
                () -> assertEquals(1, player.inventory().get(0).quantity()),
                () -> assertTrue(identification.isIdentified(purchased)));
    }

    @Test
    void buy_fullInventoryWithCompatibleStack_returnsSuccessAndMergesItem() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        player.addGold(1000);
        Potion existingStack = new Potion(Potion.Kind.HEALING, 2);
        assertTrue(player.inventory().add(existingStack));
        fillWithDaggers(player, player.inventory().capacity() - 1);

        Item purchased = shop.stock().get(1);
        int price = Shop.buyPrice(purchased);
        int goldBefore = player.gold();
        List<Item> stockBefore = List.copyOf(shop.stock());
        List<Integer> stockQuantitiesBefore = quantities(stockBefore);
        List<Item> inventoryBefore = List.copyOf(player.inventory().items());
        List<Integer> inventoryQuantitiesBefore = quantities(inventoryBefore);
        List<Item> expectedStock = new ArrayList<>(stockBefore);
        expectedStock.remove(1);
        List<Integer> expectedStockQuantities = new ArrayList<>(stockQuantitiesBefore);
        expectedStockQuantities.remove(1);
        List<Integer> expectedInventoryQuantities = new ArrayList<>(inventoryQuantitiesBefore);
        expectedInventoryQuantities.set(0, existingStack.quantity() + purchased.quantity());

        assertTrue(player.inventory().isFull());
        assertTrue(player.inventory().canAdd(purchased));
        assertFalse(identification.isIdentified(purchased));

        // Act
        String result = shop.buy(1, player, identification);

        // Assert
        assertAll(
                () -> assertTrue(result.startsWith("You buy ")),
                () -> assertEquals(goldBefore - price, player.gold()),
                () -> assertEquals(expectedStock, List.copyOf(shop.stock())),
                () -> assertEquals(expectedStockQuantities, quantities(shop.stock())),
                () -> assertEquals(inventoryBefore, List.copyOf(player.inventory().items())),
                () -> assertEquals(expectedInventoryQuantities, quantities(player.inventory().items())),
                () -> assertEquals(player.inventory().capacity(), player.inventory().size()),
                () -> assertSame(existingStack, player.inventory().get(0)),
                () -> assertTrue(identification.isIdentified(purchased)));
    }

    @Test
    void buy_goldExactlyEqualToPrice_returnsSuccessAndUsesAllGold() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        Item purchased = shop.stock().get(0);
        int price = Shop.buyPrice(purchased);
        player.addGold(price);

        // Act
        String result = shop.buy(0, player, identification);

        // Assert
        assertAll(
                () -> assertTrue(result.startsWith("You buy ")),
                () -> assertEquals(0, player.gold()),
                () -> assertSame(purchased, player.inventory().get(0)),
                () -> assertEquals(11, shop.stock().size()),
                () -> assertTrue(identification.isIdentified(purchased)));
    }

    @Test
    void buy_goldOneBelowPrice_preservesInventoryStockGoldAndIdentification() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        Item purchased = shop.stock().get(0);
        int price = Shop.buyPrice(purchased);
        player.addGold(price - 1);
        int goldBefore = player.gold();
        List<Item> stockBefore = List.copyOf(shop.stock());
        List<Integer> stockQuantitiesBefore = quantities(stockBefore);
        List<Item> inventoryBefore = List.copyOf(player.inventory().items());
        Set<Potion.Kind> knownPotionsBefore = Set.copyOf(identification.knownPotions());
        Set<Scroll.Kind> knownScrollsBefore = Set.copyOf(identification.knownScrolls());

        // Act
        String result = shop.buy(0, player, identification);

        // Assert
        assertAll(
                () -> assertEquals("\"That's " + price
                        + " gold. Come back when the purse is heavier.\"", result),
                () -> assertEquals(goldBefore, player.gold()),
                () -> assertEquals(stockBefore, List.copyOf(shop.stock())),
                () -> assertEquals(stockQuantitiesBefore, quantities(shop.stock())),
                () -> assertEquals(inventoryBefore, List.copyOf(player.inventory().items())),
                () -> assertEquals(knownPotionsBefore, identification.knownPotions()),
                () -> assertEquals(knownScrollsBefore, identification.knownScrolls()),
                () -> assertFalse(identification.isIdentified(purchased)));
    }

    @Test
    void buy_negativeOrPastEndIndex_preservesAllState() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        player.addGold(1000);
        int goldBefore = player.gold();
        List<Item> stockBefore = List.copyOf(shop.stock());
        List<Integer> stockQuantitiesBefore = quantities(stockBefore);
        List<Item> inventoryBefore = List.copyOf(player.inventory().items());
        Set<Potion.Kind> knownPotionsBefore = Set.copyOf(identification.knownPotions());
        Set<Scroll.Kind> knownScrollsBefore = Set.copyOf(identification.knownScrolls());

        // Act
        String negativeResult = shop.buy(-1, player, identification);
        String pastEndResult = shop.buy(shop.stock().size(), player, identification);

        // Assert
        assertAll(
                () -> assertEquals("Conover shrugs. \"Don't have one of those.\"", negativeResult),
                () -> assertEquals("Conover shrugs. \"Don't have one of those.\"", pastEndResult),
                () -> assertEquals(goldBefore, player.gold()),
                () -> assertEquals(stockBefore, List.copyOf(shop.stock())),
                () -> assertEquals(stockQuantitiesBefore, quantities(shop.stock())),
                () -> assertEquals(inventoryBefore, List.copyOf(player.inventory().items())),
                () -> assertEquals(knownPotionsBefore, identification.knownPotions()),
                () -> assertEquals(knownScrollsBefore, identification.knownScrolls()));
    }

    @Test
    void sell_validWholeStackAddsExpectedGoldRemovesPackAndStocksItem() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        Potion potion = new Potion(Potion.Kind.HEALING, 3);
        assertTrue(player.inventory().add(potion));
        int goldBefore = player.gold();
        int stockSizeBefore = shop.stock().size();
        int expectedPrice = 3 * potion.value() * Shop.SELL_PERCENT / 100;
        assertEquals(Shop.sellPrice(potion), expectedPrice);

        // Act
        String result = shop.sell(potion, player, identification);

        // Assert
        assertAll(
                () -> assertTrue(result.startsWith("You sell ")),
                () -> assertEquals(goldBefore + expectedPrice, player.gold()),
                () -> assertFalse(player.inventory().contains(potion)),
                () -> assertEquals(0, player.inventory().size()),
                () -> assertEquals(stockSizeBefore + 1, shop.stock().size()),
                () -> assertSame(potion, shop.stock().get(shop.stock().size() - 1)));
    }

    @Test
    void sell_equippedWeaponRejectedWithoutStateChange() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        assertTrue(player.inventory().add(weapon));
        player.setWeapon(weapon);
        int goldBefore = player.gold();
        List<Item> stockBefore = List.copyOf(shop.stock());
        List<Item> inventoryBefore = List.copyOf(player.inventory().items());
        List<Integer> quantitiesBefore = quantities(inventoryBefore);

        // Act
        String result = shop.sell(weapon, player, identification);

        // Assert
        assertAll(
                () -> assertEquals("\"Take it off first, friend.\"", result),
                () -> assertEquals(goldBefore, player.gold()),
                () -> assertEquals(stockBefore, List.copyOf(shop.stock())),
                () -> assertEquals(inventoryBefore, List.copyOf(player.inventory().items())),
                () -> assertEquals(quantitiesBefore, quantities(player.inventory().items())),
                () -> assertSame(weapon, player.weapon()));
    }

    @Test
    void sell_equippedArmorRejectedWithoutStateChange() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        Armor armor = new Armor(Armor.Kind.LEATHER, 0, true);
        assertTrue(player.inventory().add(armor));
        player.setWornArmor(armor);
        int goldBefore = player.gold();
        List<Item> stockBefore = List.copyOf(shop.stock());
        List<Item> inventoryBefore = List.copyOf(player.inventory().items());
        List<Integer> quantitiesBefore = quantities(inventoryBefore);

        // Act
        String result = shop.sell(armor, player, identification);

        // Assert
        assertAll(
                () -> assertEquals("\"Take it off first, friend.\"", result),
                () -> assertEquals(goldBefore, player.gold()),
                () -> assertEquals(stockBefore, List.copyOf(shop.stock())),
                () -> assertEquals(inventoryBefore, List.copyOf(player.inventory().items())),
                () -> assertEquals(quantitiesBefore, quantities(player.inventory().items())),
                () -> assertSame(armor, player.wornArmor()));
    }

    @Test
    void sell_questItemRejectedWithoutStateChange() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        QuestItem diploma = new QuestItem(QuestItem.Kind.DIPLOMA, 1);
        assertTrue(player.inventory().add(diploma));
        int goldBefore = player.gold();
        List<Item> stockBefore = List.copyOf(shop.stock());
        List<Item> inventoryBefore = List.copyOf(player.inventory().items());
        List<Integer> quantitiesBefore = quantities(inventoryBefore);
        assertEquals(0, Shop.sellPrice(diploma));

        // Act
        String result = shop.sell(diploma, player, identification);

        // Assert
        assertAll(
                () -> assertEquals("\"I couldn't put a price on that.\"", result),
                () -> assertEquals(goldBefore, player.gold()),
                () -> assertEquals(stockBefore, List.copyOf(shop.stock())),
                () -> assertEquals(inventoryBefore, List.copyOf(player.inventory().items())),
                () -> assertEquals(quantitiesBefore, quantities(player.inventory().items())),
                () -> assertTrue(player.inventory().contains(diploma)));
    }

    @Test
    void sell_itemNotInPackRejectedWithoutStateChange() {
        // Arrange
        Shop shop = new Shop(new ItemGenerator(), new SplitMixRng(7L));
        Player player = new Player("Tester", new Position(1, 1));
        Identification identification = new Identification(new SplitMixRng(11L));
        Potion unowned = new Potion(Potion.Kind.HEALING, 2);
        int goldBefore = player.gold();
        List<Item> stockBefore = List.copyOf(shop.stock());
        List<Item> inventoryBefore = List.copyOf(player.inventory().items());

        // Act
        String result = shop.sell(unowned, player, identification);

        // Assert
        assertAll(
                () -> assertEquals("\"You don't seem to have that.\"", result),
                () -> assertEquals(goldBefore, player.gold()),
                () -> assertEquals(stockBefore, List.copyOf(shop.stock())),
                () -> assertEquals(inventoryBefore, List.copyOf(player.inventory().items())),
                () -> assertFalse(player.inventory().contains(unowned)));
    }

    private static void fillWithDaggers(Player player, int count) {
        for (int i = 0; i < count; i++) {
            assertTrue(player.inventory().add(new Weapon(Weapon.Kind.DAGGER, 0, false)));
        }
    }

    private static List<Integer> quantities(List<? extends Item> items) {
        return items.stream().map(Item::quantity).toList();
    }
}
