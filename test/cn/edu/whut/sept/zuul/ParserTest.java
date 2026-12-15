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
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试解析器按输入文本返回对应的命令对象，并正确填入第二个词。
 */
class ParserTest
{
    private InputStream originalIn;
    private PrintStream originalOut;

    @BeforeEach
    void setUp()
    {
        originalIn = System.in;
        originalOut = System.out;
        System.setOut(new PrintStream(new ByteArrayOutputStream(), true, StandardCharsets.UTF_8));
    }

    @AfterEach
    void tearDown()
    {
        System.setIn(originalIn);
        System.setOut(originalOut);
    }

    private Parser parserFor(String input)
    {
        System.setIn(new ByteArrayInputStream(input.getBytes(StandardCharsets.UTF_8)));
        return new Parser();
    }

    @Test
    void goWithDirectionReturnsGoCommandWithSecondWord()
    {
        Command command = parserFor("go east\n").getCommand();

        assertInstanceOf(GoCommand.class, command);
        assertTrue(command.hasSecondWord());
        assertEquals("east", command.getSecondWord());
    }

    @Test
    void commandWithoutSecondWordHasNoSecondWord()
    {
        Command command = parserFor("go\n").getCommand();

        assertInstanceOf(GoCommand.class, command);
        assertFalse(command.hasSecondWord());
        assertNull(command.getSecondWord());
    }

    @Test
    void quitAndHelpAreRecognised()
    {
        Parser parser = parserFor("quit\nhelp\n");

        assertInstanceOf(QuitCommand.class, parser.getCommand());
        assertInstanceOf(HelpCommand.class, parser.getCommand());
    }

    @Test
    void unknownWordReturnsUnknownCommand()
    {
        Parser parser = parserFor("dance\ndance now\n");

        assertInstanceOf(UnknownCommand.class, parser.getCommand());
        assertInstanceOf(UnknownCommand.class, parser.getCommand());
    }

    @Test
    void blankLineIsTreatedAsUnknown()
    {
        Command command = parserFor("\n").getCommand();

        assertInstanceOf(UnknownCommand.class, command);
    }

    @Test
    void secondWordDoesNotLeakToNextCommand()
    {
        Parser parser = parserFor("go east\ngo\n");

        Command first = parser.getCommand();
        assertEquals("east", first.getSecondWord());

        Command second = parser.getCommand();
        assertFalse(second.hasSecondWord());
        assertNull(second.getSecondWord());
    }

    @Test
    void wordsAfterSecondWordAreIgnored()
    {
        Command command = parserFor("go east now\n").getCommand();

        assertInstanceOf(GoCommand.class, command);
        assertEquals("east", command.getSecondWord());
    }
}
