package cn.edu.whut.sept.zuul;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * 测试 help 命令输出的帮助信息与命令词列表。
 */
class HelpCommandTest
{
    private Game game;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        game = new Game();
    }

    @AfterEach
    void tearDown()
    {
        System.setOut(originalOut);
    }

    @Test
    void helpPrintsGuideAndAllCommandWords()
    {
        HelpCommand command = new HelpCommand(new CommandWords());

        assertFalse(command.execute(game));

        String expected = "You are lost. You are alone. You wander\n"
                + "around at the university.\n"
                + "\n"
                + "Your command words are:\n"
                + "go  back  look  take  drop  items  eat  help  quit  \n";
        String actual = captured.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertEquals(expected, actual);
    }
}
