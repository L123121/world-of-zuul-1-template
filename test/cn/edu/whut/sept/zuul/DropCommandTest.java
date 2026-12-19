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
 * 测试 drop 命令的缺参数、未携带与成功丢弃分支。
 */
class DropCommandTest
{
    private Game game;
    private DropCommand command;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        game = new Game();
        command = new DropCommand();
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
    void dropWithoutNamePrintsHint()
    {
        assertFalse(command.execute(game));
        assertEquals("Drop what?", output().trim());
    }

    @Test
    void dropItemNotCarriedPrintsMessage()
    {
        command.setSecondWord("ghost");

        assertFalse(command.execute(game));
        assertEquals("You are not carrying ghost.", output().trim());
    }

    @Test
    void dropMovesItemFromInventoryToCurrentRoom()
    {
        Room outside = game.getCurrentRoom();
        game.getPlayer().take(outside.removeItem("umbrella"));

        command.setSecondWord("umbrella");
        assertFalse(command.execute(game));

        assertEquals("You drop the umbrella(2kg).", output().trim());
        assertNotNull(outside.findItem("umbrella"));
        assertNull(game.getPlayer().findItem("umbrella"));
        assertEquals(0, game.getPlayer().getCarriedWeight());
    }

    @Test
    void dropInAnotherRoomPlacesItemThere()
    {
        Room outside = game.getCurrentRoom();
        game.getPlayer().take(outside.removeItem("umbrella"));
        Room theater = outside.getExit("east");
        game.setCurrentRoom(theater);

        command.setSecondWord("umbrella");
        assertFalse(command.execute(game));

        assertNotNull(theater.findItem("umbrella"));
        assertNull(outside.findItem("umbrella"));
        assertNull(game.getPlayer().findItem("umbrella"));
    }
}
