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
 * 测试 quit 命令在有无第二个词时的退出判定与提示输出。
 */
class QuitCommandTest
{
    private Game game;
    private QuitCommand command;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        game = new Game();
        command = new QuitCommand();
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
    void quitWithoutSecondWordRequestsExit()
    {
        assertTrue(command.execute(game));
        assertEquals("", output());
    }

    @Test
    void quitWithSecondWordDoesNotExit()
    {
        command.setSecondWord("now");
        assertFalse(command.execute(game));
        assertEquals("Quit what?", output().trim());
    }

    @Test
    void resettingSecondWordAllowsQuitAgain()
    {
        command.setSecondWord("now");
        command.execute(game);
        captured.reset();

        command.setSecondWord(null);
        assertTrue(command.execute(game));
        assertEquals("", output());
    }
}
