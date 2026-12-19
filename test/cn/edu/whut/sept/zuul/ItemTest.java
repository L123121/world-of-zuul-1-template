package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 测试 Item 的属性读取、参数校验与展示格式。
 */
class ItemTest
{
    @Test
    void exposesConstructedProperties()
    {
        Item item = new Item("umbrella", "a black umbrella", 2);

        assertEquals("umbrella", item.getName());
        assertEquals("a black umbrella", item.getDescription());
        assertEquals(2, item.getWeight());
    }

    @Test
    void rejectsBlankName()
    {
        assertThrows(IllegalArgumentException.class, () -> new Item("  ", "desc", 1));
        assertThrows(IllegalArgumentException.class, () -> new Item(null, "desc", 1));
    }

    @Test
    void rejectsNegativeWeight()
    {
        assertThrows(IllegalArgumentException.class, () -> new Item("stone", "heavy", -1));
    }

    @Test
    void allowsZeroWeight()
    {
        Item feather = new Item("feather", "a feather", 0);

        assertEquals(0, feather.getWeight());
    }

    @Test
    void toStringContainsNameAndWeight()
    {
        Item item = new Item("cookie", "sweet", 1);

        assertEquals("cookie(1kg)", item.toString());
    }
}
