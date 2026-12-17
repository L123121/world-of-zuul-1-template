package cn.edu.whut.sept.zuul;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNull;

/**
 * 测试命令词表的查找能力与命令词展示顺序。
 */
class CommandWordsTest
{
    private CommandWords words;
    private PrintStream originalOut;
    private ByteArrayOutputStream captured;

    @BeforeEach
    void setUp()
    {
        originalOut = System.out;
        captured = new ByteArrayOutputStream();
        System.setOut(new PrintStream(captured, true, StandardCharsets.UTF_8));
        words = new CommandWords();
    }

    @AfterEach
    void tearDown()
    {
        System.setOut(originalOut);
    }

    @Test
    void getReturnsCommandObjectForRegisteredWord()
    {
        assertInstanceOf(GoCommand.class, words.get("go"));
        assertInstanceOf(BackCommand.class, words.get("back"));
        assertInstanceOf(LookCommand.class, words.get("look"));
        assertInstanceOf(TakeCommand.class, words.get("take"));
        assertInstanceOf(DropCommand.class, words.get("drop"));
        assertInstanceOf(ItemsCommand.class, words.get("items"));
        assertInstanceOf(EatCommand.class, words.get("eat"));
        assertInstanceOf(QuitCommand.class, words.get("quit"));
        assertInstanceOf(HelpCommand.class, words.get("help"));
    }

    @Test
    void getReturnsNullForUnregisteredWord()
    {
        assertNull(words.get("dance"));
        assertNull(words.get(""));
    }

    @Test
    void getReturnsNullForNullWord()
    {
        assertNull(words.get(null));
    }

    @Test
    void showAllPrintsWordsInRegistrationOrder()
    {
        words.showAll();

        String output = captured.toString(StandardCharsets.UTF_8).replace("\r\n", "\n");
        assertEquals("go  back  look  take  drop  items  eat  help  quit  \n", output);
    }
}
