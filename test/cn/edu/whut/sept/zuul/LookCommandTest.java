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
 * 测试 look 命令查看当前房间描述、出口与物品清单。
 */
class LookCommandTest
{
    private Game game;
    private LookCommand command;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        game = new Game();
        command = new LookCommand();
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
    void lookPrintsCurrentRoomDescription()
    {
        assertFalse(command.execute(game));

        String out = output();
        assertTrue(out.startsWith("You are outside the main entrance of the university.\n"));
        assertTrue(out.contains("Exits:"));
        assertTrue(out.contains("Items: umbrella(2kg)"));
    }

    @Test
    void lookIncludesItemsAddedToCurrentRoom()
    {
        game.getCurrentRoom().addItem(new Item("lantern", "a rusty lantern", 1));

        assertFalse(command.execute(game));

        assertTrue(output().contains("Items: umbrella(2kg) lantern(1kg)"));
    }

    @Test
    void lookRefusesExtraWords()
    {
        command.setSecondWord("around");

        assertFalse(command.execute(game));
        assertEquals("Look what?", output().trim());
    }

    @Test
    void lookAfterMovingShowsNewRoom()
    {
        GoCommand go = new GoCommand();
        go.setSecondWord("east");
        go.execute(game);
        captured.reset();

        assertFalse(command.execute(game));

        assertTrue(output().startsWith("You are in a lecture theater.\n"));
    }
}
