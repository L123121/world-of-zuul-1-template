package cn.edu.whut.sept.zuul;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 集成测试游戏主循环：脚本化输入下命令的分派、状态变化与退出流程。
 */
class GameTest
{
    private InputStream originalIn;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalIn = System.in;
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown()
    {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private Game gameWithInput(String input)
    {
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        return new Game();
    }

    private String output()
    {
        return captured.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    @Test
    void playMovesPlayerAndEndsOnQuit()
    {
        Game game = gameWithInput("go east\nquit\n");

        game.play();

        assertEquals("in a lecture theater", game.getCurrentRoom().getShortDescription());
        String out = output();
        assertTrue(out.contains("Welcome to the World of Zuul!"));
        assertTrue(out.contains("You are outside the main entrance of the university."));
        assertTrue(out.contains("Items: umbrella(2kg)"));
        assertTrue(out.contains("You are in a lecture theater."));
        assertTrue(out.contains("Thank you for playing.  Good bye."));
    }

    @Test
    void unknownCommandKeepsGameRunning()
    {
        Game game = gameWithInput("dance\nquit\n");

        game.play();

        String out = output();
        assertTrue(out.contains("I don't know what you mean..."));
        assertTrue(out.contains("Thank you for playing.  Good bye."));
    }

    @Test
    void quitWithExtraWordDoesNotEndGame()
    {
        Game game = gameWithInput("quit now\nquit\n");

        game.play();

        String out = output();
        assertTrue(out.contains("Quit what?"));
        assertTrue(out.contains("Thank you for playing.  Good bye."));
    }

    @Test
    void helpCommandListsAllWordsDuringPlay()
    {
        Game game = gameWithInput("help\nquit\n");

        game.play();

        assertTrue(output().contains("Your command words are:\ngo  back  look  take  drop  items  eat  help  quit  \n"));
    }

    @Test
    void failedMoveLeavesPlayerInPlace()
    {
        Game game = gameWithInput("go north\ngo\nquit\n");

        game.play();

        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        String out = output();
        assertTrue(out.contains("There is no door!"));
        assertTrue(out.contains("Go where?"));
    }

    @Test
    void lookShowsCurrentRoomItemsDuringPlay()
    {
        Game game = gameWithInput("go east\nlook\nquit\n");

        game.play();

        assertTrue(output().contains("Items: notes(1kg)"));
    }

    @Test
    void playerStartsOutsideAndSharesCurrentRoom()
    {
        Game game = new Game();

        assertSame(game.getCurrentRoom(), game.getPlayer().getCurrentRoom());
        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        assertEquals("freshman", game.getPlayer().getName());
    }

    @Test
    void takeItemsDropFlowDuringPlay()
    {
        Game game = gameWithInput("take umbrella\nitems\ngo east\ndrop umbrella\nlook\nquit\n");

        game.play();

        String out = output();
        assertTrue(out.contains("You pick up the umbrella(2kg)."));
        assertTrue(out.contains("Items in this room: (none)"));
        assertTrue(out.contains("Total: 2/10kg"));
        assertTrue(out.contains("You drop the umbrella(2kg)."));
        assertTrue(out.contains("Items: notes(1kg) umbrella(2kg)"));
    }

    @Test
    void moveToRecordsHistoryAndGoBackReturnsToPreviousRoom()
    {
        Game game = new Game();
        Room outside = game.getCurrentRoom();
        Room lab = outside.getExit("south");

        game.moveTo(lab);
        assertSame(lab, game.getCurrentRoom());

        assertSame(outside, game.goBack());
        assertSame(outside, game.getCurrentRoom());
        assertNull(game.goBack());
    }

    @Test
    void goBackCanRetraceMultipleSteps()
    {
        Game game = new Game();
        Room outside = game.getCurrentRoom();
        Room lab = outside.getExit("south");
        Room office = lab.getExit("east");

        game.moveTo(lab);
        game.moveTo(office);

        assertSame(lab, game.goBack());
        assertSame(outside, game.goBack());
        assertNull(game.goBack());
        assertSame(outside, game.getCurrentRoom());
    }

    @Test
    void setCurrentRoomDoesNotRecordHistory()
    {
        Game game = new Game();
        Room lab = game.getCurrentRoom().getExit("south");

        game.setCurrentRoom(lab);

        assertSame(lab, game.getCurrentRoom());
        assertNull(game.goBack());
        assertSame(lab, game.getCurrentRoom());
    }

    @Test
    void backCommandRetracesStepsDuringPlay()
    {
        Game game = gameWithInput("go south\ngo east\nback\nback\nback\nquit\n");

        game.play();

        assertEquals("outside the main entrance of the university",
                game.getCurrentRoom().getShortDescription());
        String out = output();
        assertTrue(out.contains("You retrace your steps."));
        assertTrue(out.contains("You are in a computing lab."));
        assertTrue(out.contains("You are already at the start; there is nowhere to go back to."));
    }

    @Test
    void eatCookieFromGroundDuringPlayRaisesCapacity()
    {
        Game game = gameWithInput("go south\ngo east\neat cookie\nitems\nquit\n");

        game.play();

        String out = output();
        assertTrue(out.contains("You eat the magic cookie. A warm feeling spreads through you."));
        assertTrue(out.contains("Your carrying capacity is now 15kg."));
        assertTrue(out.contains("Total: 0/15kg"));
        assertNull(game.getCurrentRoom().findItem("cookie"));
    }
}
