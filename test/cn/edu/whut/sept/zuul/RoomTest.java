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
 * 测试 Room 的出口连接与物品容器。
 */
class RoomTest
{
    private Room room;

    @BeforeEach
    void setUp()
    {
        room = new Room("in a lecture theater");
    }

    @Test
    void newRoomHasNoItemsAndZeroWeight()
    {
        assertTrue(room.getItems().isEmpty());
        assertEquals(0, room.getTotalWeight());
    }

    @Test
    void roomCanHoldMultipleItems()
    {
        room.addItem(new Item("notes", "lecture notes", 1));
        room.addItem(new Item("laptop", "a laptop", 3));

        assertEquals(2, room.getItems().size());
        assertEquals(4, room.getTotalWeight());
    }

    @Test
    void findItemByName()
    {
        Item notes = new Item("notes", "lecture notes", 1);
        room.addItem(notes);

        assertSame(notes, room.findItem("notes"));
        assertNull(room.findItem("ghost"));
    }

    @Test
    void removeItemTakesItOutOfTheRoom()
    {
        room.addItem(new Item("notes", "lecture notes", 1));

        Item removed = room.removeItem("notes");

        assertEquals("notes", removed.getName());
        assertNull(room.findItem("notes"));
        assertEquals(0, room.getTotalWeight());
    }

    @Test
    void removeMissingItemReturnsNullAndKeepsOthers()
    {
        room.addItem(new Item("notes", "lecture notes", 1));

        assertNull(room.removeItem("ghost"));
        assertEquals(1, room.getItems().size());
    }

    @Test
    void itemListIsUnmodifiable()
    {
        room.addItem(new Item("notes", "lecture notes", 1));

        assertThrows(UnsupportedOperationException.class, () -> room.getItems().clear());
    }

    @Test
    void longDescriptionShowsExitsAndItems()
    {
        room.setExit("west", new Room("outside"));
        room.addItem(new Item("notes", "lecture notes", 1));

        String description = room.getLongDescription();

        assertTrue(description.contains("Exits: west"));
        assertTrue(description.contains("notes(1kg)"));
    }

    @Test
    void longDescriptionOmitsItemSectionWhenEmpty()
    {
        room.setExit("west", new Room("outside"));

        assertFalse(room.getLongDescription().contains("Items:"));
    }

    @Test
    void longDescriptionWithoutItemsKeepsOriginalFormat()
    {
        room.setExit("west", new Room("outside"));

        assertEquals("You are in a lecture theater.\nExits: west", room.getLongDescription());
    }

    @Test
    void missingExitReturnsNull()
    {
        assertNull(room.getExit("north"));
    }
}
