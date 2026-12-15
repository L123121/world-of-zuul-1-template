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
 * 测试未知命令的提示输出，以及第二个词不影响其行为。
 */
class UnknownCommandTest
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

    private String output()
    {
        return captured.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
    }

    @Test
    void unknownCommandPrintsHintAndContinues()
    {
        UnknownCommand command = new UnknownCommand();

        assertFalse(command.execute(game));
        assertEquals("I don't know what you mean...", output().trim());
    }

    @Test
    void unknownCommandIgnoresSecondWord()
    {
        UnknownCommand command = new UnknownCommand();
        command.setSecondWord("east");

        assertFalse(command.execute(game));
        assertEquals("I don't know what you mean...", output().trim());
    }
}
