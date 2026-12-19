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
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 eat 命令：背包取用、直接吃地面物品、负重已满时吃饼干、非食物与缺失分支。
 */
class EatCommandTest
{
    private Game game;
    private EatCommand command;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        game = new Game();
        command = new EatCommand();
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

    private Room moveToOffice()
    {
        Room office = game.getCurrentRoom().getExit("south").getExit("east");
        game.setCurrentRoom(office);
        captured.reset();
        return office;
    }

    @Test
    void eatWithoutNamePrintsHint()
    {
        assertFalse(command.execute(game));
        assertEquals("Eat what?", output().trim());
    }

    @Test
    void eatMissingItemPrintsNotFound()
    {
        command.setSecondWord("ghost");

        assertFalse(command.execute(game));
        assertEquals("You cannot find any ghost here.", output().trim());
    }

    @Test
    void eatInedibleItemIsRejected()
    {
        command.setSecondWord("umbrella");

        assertFalse(command.execute(game));

        assertEquals("umbrella is not edible.", output().trim());
        assertNotNull(game.getCurrentRoom().findItem("umbrella"));
        assertEquals(Player.DEFAULT_MAX_WEIGHT, game.getPlayer().getMaxWeight());
    }

    @Test
    void eatCookieFromInventoryRaisesCapacity()
    {
        Room office = moveToOffice();
        game.getPlayer().take(office.removeItem("cookie"));
        captured.reset();

        command.setSecondWord("cookie");
        assertFalse(command.execute(game));

        assertEquals("You eat the magic cookie. A warm feeling spreads through you.\n"
                + "Your carrying capacity is now 15kg.", output().trim());
        assertNull(game.getPlayer().findItem("cookie"));
        assertEquals(Player.DEFAULT_MAX_WEIGHT + MagicCookie.BONUS_WEIGHT,
                game.getPlayer().getMaxWeight());
    }

    @Test
    void eatCookieFromGroundRaisesCapacity()
    {
        Room office = moveToOffice();

        command.setSecondWord("cookie");
        assertFalse(command.execute(game));

        assertTrue(output().contains("Your carrying capacity is now 15kg."));
        assertNull(office.findItem("cookie"));
        assertEquals(15, game.getPlayer().getMaxWeight());
        assertEquals(0, game.getPlayer().getCarriedWeight());
    }

    @Test
    void eatCookieFromGroundWhileOverloaded()
    {
        Room office = moveToOffice();
        game.getPlayer().take(new Item("crate", "a wooden crate", Player.DEFAULT_MAX_WEIGHT));
        captured.reset();

        command.setSecondWord("cookie");
        assertFalse(command.execute(game));

        assertTrue(output().contains("Your carrying capacity is now 15kg."));
        assertNull(office.findItem("cookie"));
        assertEquals(15, game.getPlayer().getMaxWeight());
        assertEquals(Player.DEFAULT_MAX_WEIGHT, game.getPlayer().getCarriedWeight());
    }
}
