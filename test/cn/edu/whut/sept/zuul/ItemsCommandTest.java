package cn.edu.whut.sept.zuul;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 items 命令对房间物品与背包内容的清单输出。
 */
class ItemsCommandTest
{
    private Game game;
    private ItemsCommand command;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        game = new Game();
        command = new ItemsCommand();
    }

    @AfterEach
    void tearDown()
    {
        System.setOut(originalOut);
    }

    private String output()
    {
        return captured.toString(StandardCharsets.UTF_8).replace("\r\n", "\n").trim();
    }

    @Test
    void itemsListsRoomItemsAndEmptyInventory()
    {
        assertFalse(command.execute(game));

        String expected = "Items in this room:\n"
                + "  umbrella(2kg) - a black umbrella someone left behind\n"
                + "Total weight here: 2kg\n"
                + "You are carrying: (nothing)\n"
                + "Total: 0/10kg";
        assertEquals(expected, output());
    }

    @Test
    void itemsAfterTakingShowsEmptyRoomAndCarriedItem()
    {
        Item umbrella = game.getCurrentRoom().removeItem("umbrella");
        game.getPlayer().take(umbrella);
        captured.reset();

        assertFalse(command.execute(game));

        String expected = "Items in this room: (none)\n"
                + "Total weight here: 0kg\n"
                + "You are carrying:\n"
                + "  umbrella(2kg) - a black umbrella someone left behind\n"
                + "Total: 2/10kg";
        assertEquals(expected, output());
    }

    @Test
    void itemsShowsAllItemsAndTotalWeightInRoom()
    {
        game.setCurrentRoom(game.getCurrentRoom().getExit("south"));

        assertFalse(command.execute(game));

        String out = output();
        assertTrue(out.startsWith("Items in this room:\n"
                + "  keyboard(3kg) - a mechanical keyboard\n"
                + "  monitor(8kg) - a heavy CRT monitor\n"
                + "Total weight here: 11kg\n"));
    }

    @Test
    void itemsRejectsExtraWords()
    {
        command.setSecondWord("now");

        assertFalse(command.execute(game));
        assertEquals("Items takes no argument.", output());
    }
}
