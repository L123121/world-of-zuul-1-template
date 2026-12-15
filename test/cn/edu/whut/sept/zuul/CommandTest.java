package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 Command 抽象基类对第二个词的存取与判断，借助具体子类 GoCommand 构造实例。
 */
class CommandTest
{
    private Command command;

    @BeforeEach
    void setUp()
    {
        command = new GoCommand();
    }

    @Test
    void newCommandHasNoSecondWord()
    {
        assertNull(command.getSecondWord());
        assertFalse(command.hasSecondWord());
    }

    @Test
    void setSecondWordStoresValue()
    {
        command.setSecondWord("east");
        assertEquals("east", command.getSecondWord());
        assertTrue(command.hasSecondWord());
    }

    @Test
    void setSecondWordToNullClearsPreviousValue()
    {
        command.setSecondWord("east");
        command.setSecondWord(null);
        assertNull(command.getSecondWord());
        assertFalse(command.hasSecondWord());
    }
}
