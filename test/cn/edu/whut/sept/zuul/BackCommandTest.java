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
 * 测试 back 命令的逐层回退、起点边界与多余参数处理。
 */
class BackCommandTest
{
    private Game game;
    private BackCommand command;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        game = new Game();
        command = new BackCommand();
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

    private void go(String direction)
    {
        GoCommand go = new GoCommand();
        go.setSecondWord(direction);
        go.execute(game);
        captured.reset();
    }

    @Test
    void backAtStartReportsNowhereToGo()
    {
        assertFalse(command.execute(game));

        assertEquals("You are already at the start; there is nowhere to go back to.",
                output().trim());
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
    }

    @Test
    void backReturnsToPreviousRoomAndPrintsIt()
    {
        go("east");

        assertFalse(command.execute(game));

        String out = output();
        assertTrue(out.startsWith("You retrace your steps.\n"));
        assertTrue(out.contains("You are outside the main entrance of the university."));
        assertTrue(out.contains("Items: umbrella(2kg)"));
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
    }

    @Test
    void backRetracesMultipleStepsToTheStart()
    {
        go("south");
        go("east");
        assertEquals("in the computing admin office",
                game.getCurrentRoom().getShortDescription());

        command.execute(game);
        assertEquals("in a computing lab", game.getCurrentRoom().getShortDescription());

        command.execute(game);
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());

        captured.reset();
        command.execute(game);
        assertEquals("You are already at the start; there is nowhere to go back to.",
                output().trim());
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
    }

    @Test
    void backRejectsSecondWord()
    {
        go("east");
        command.setSecondWord("twice");

        assertFalse(command.execute(game));

        assertEquals("Back takes no argument.", output().trim());
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
    }
}
