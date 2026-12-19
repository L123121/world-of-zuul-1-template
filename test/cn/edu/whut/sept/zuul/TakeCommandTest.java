package cn.edu.whut.sept.zuul;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 测试 take 命令的拾取、缺参数、物品不存在与超重分支。
 */
class TakeCommandTest
{
    private Game game;
    private TakeCommand command;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        game = new Game();
        command = new TakeCommand();
    }

    @AfterEach
    void tearDown()
    {
        System.setOut(originalOut);
    }

    private String output()
    {
        return captured.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    @Test
    void takeWithoutNamePrintsHint()
    {
        assertFalse(command.execute(game));
        assertEquals("Take what?", output().trim());
    }

    @Test
    void takeMissingItemPrintsNotFound()
    {
        command.setSecondWord("ghost");

        assertFalse(command.execute(game));
        assertEquals("There is no ghost here.", output().trim());
    }

    @Test
    void takeItemMovesItFromRoomToInventory()
    {
        command.setSecondWord("umbrella");

        assertFalse(command.execute(game));

        assertEquals("You pick up the umbrella(2kg).", output().trim());
        assertNull(game.getCurrentRoom().findItem("umbrella"));
        assertNotNull(game.getPlayer().findItem("umbrella"));
        assertEquals(2, game.getPlayer().getCarriedWeight());
    }

    @Test
    void takeOverweightItemIsRejected()
    {
        Room lab = game.getCurrentRoom().getExit("south");
        game.setCurrentRoom(lab);
        game.getPlayer().take(new Item("crate", "a wooden crate", 8));
        captured.reset();

        command.setSecondWord("monitor");
        assertFalse(command.execute(game));

        assertEquals("You cannot carry any more: monitor weighs 8kg, and you are already carrying 8/10kg.",
                output().trim());
        assertNotNull(lab.findItem("monitor"));
        assertNull(game.getPlayer().findItem("monitor"));
        assertEquals(8, game.getPlayer().getCarriedWeight());
    }

    @Test
    void takeExactlyReachingLimitIsAllowed()
    {
        game.getPlayer().take(new Item("crate", "a wooden crate", 8));
        captured.reset();

        command.setSecondWord("umbrella");
        assertFalse(command.execute(game));

        assertEquals("You pick up the umbrella(2kg).", output().trim());
        assertEquals(Player.DEFAULT_MAX_WEIGHT, game.getPlayer().getCarriedWeight());
    }

    @Test
    void takeOnlyWorksForItemsInCurrentRoom()
    {
        command.setSecondWord("notes");

        assertFalse(command.execute(game));

        assertEquals("There is no notes here.", output().trim());
        assertEquals(0, game.getPlayer().getCarriedWeight());
    }
}
