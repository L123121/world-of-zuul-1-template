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
 * 测试 go 命令的移动成功、缺方向、无出口三种分支及连续移动。
 */
class GoCommandTest
{
    private Game game;
    private GoCommand command;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        game = new Game();
        command = new GoCommand();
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
    void goWithoutDirectionPrintsHintAndStays()
    {
        assertFalse(command.execute(game));
        assertEquals("Go where?", output().trim());
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
    }

    @Test
    void goInvalidDirectionPrintsNoDoorAndStays()
    {
        command.setSecondWord("north");
        assertFalse(command.execute(game));
        assertEquals("There is no door!", output().trim());
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
    }

    @Test
    void goValidDirectionMovesAndPrintsNewRoom()
    {
        command.setSecondWord("east");
        assertFalse(command.execute(game));
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
        assertEquals("You are in a lecture theater.\nExits: west\nItems: notes(1kg)\n", output());
    }

    @Test
    void goSequenceCanWalkThroughSeveralRooms()
    {
        command.setSecondWord("south");
        command.execute(game);
        command.setSecondWord("east");
        command.execute(game);
        assertEquals("in the computing admin office",
                game.getCurrentRoom().getShortDescription());

        command.setSecondWord("west");
        command.execute(game);
        command.setSecondWord("north");
        command.execute(game);
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
    }

    @Test
    void staleSecondWordDoesNotLeakAfterReset()
    {
        command.setSecondWord("east");
        command.execute(game);
        captured.reset();

        command.setSecondWord(null);
        assertFalse(command.execute(game));
        assertEquals("Go where?", output().trim());
        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
    }
}
