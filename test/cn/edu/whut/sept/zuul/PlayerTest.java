package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 Player 的房间记录、背包与负重规则。
 */
class PlayerTest
{
    private Room startRoom;
    private Player player;

    @BeforeEach
    void setUp()
    {
        startRoom = new Room("outside");
        player = new Player("tester", startRoom);
    }

    @Test
    void newPlayerStartsEmptyWithDefaultLimit()
    {
        assertEquals("tester", player.getName());
        assertSame(startRoom, player.getCurrentRoom());
        assertTrue(player.getInventory().isEmpty());
        assertEquals(0, player.getCarriedWeight());
        assertEquals(Player.DEFAULT_MAX_WEIGHT, player.getMaxWeight());
    }

    @Test
    void canTakeItemWithinCapacity()
    {
        Item notebook = new Item("notebook", "a notebook", 3);

        assertTrue(player.take(notebook));
        assertEquals(3, player.getCarriedWeight());
        assertSame(notebook, player.findItem("notebook"));
    }

    @Test
    void allowsExactCapacity()
    {
        assertTrue(player.take(new Item("a", "item a", 6)));
        assertTrue(player.take(new Item("b", "item b", 4)));

        assertEquals(Player.DEFAULT_MAX_WEIGHT, player.getCarriedWeight());
    }

    @Test
    void rejectsOverweightAndLeavesInventoryUnchanged()
    {
        player.take(new Item("a", "item a", 8));

        assertFalse(player.canCarry(new Item("b", "item b", 3)));
        assertFalse(player.take(new Item("b", "item b", 3)));
        assertEquals(8, player.getCarriedWeight());
        assertEquals(1, player.getInventory().size());
    }

    @Test
    void dropRemovesItemFromInventory()
    {
        player.take(new Item("stone", "a stone", 5));

        Item dropped = player.drop("stone");

        assertEquals("stone", dropped.getName());
        assertEquals(0, player.getCarriedWeight());
        assertNull(player.findItem("stone"));
    }

    @Test
    void dropMissingItemReturnsNull()
    {
        assertNull(player.drop("ghost"));
    }

    @Test
    void increasedLimitAllowsPreviouslyOverweightItem()
    {
        Item monitor = new Item("monitor", "a heavy monitor", 12);

        assertFalse(player.take(monitor));

        player.increaseMaxWeight(5);

        assertEquals(15, player.getMaxWeight());
        assertTrue(player.take(monitor));
    }

    @Test
    void rejectsNonPositiveWeightBonus()
    {
        assertThrows(IllegalArgumentException.class, () -> player.increaseMaxWeight(0));
        assertThrows(IllegalArgumentException.class, () -> player.increaseMaxWeight(-3));
    }

    @Test
    void inventoryViewIsUnmodifiable()
    {
        player.take(new Item("a", "item a", 1));

        assertThrows(UnsupportedOperationException.class, () -> player.getInventory().clear());
    }

    @Test
    void describeInventoryListsItemsAndWeight()
    {
        player.take(new Item("beer", "a pint", 1));

        String text = player.describeInventory();

        assertTrue(text.contains("beer(1kg)"));
        assertTrue(text.contains("1/10kg"));
    }

    @Test
    void describeInventoryHandlesEmptyBag()
    {
        assertTrue(player.describeInventory().contains("(nothing)"));
        assertTrue(player.describeInventory().contains("0/10kg"));
    }
}
