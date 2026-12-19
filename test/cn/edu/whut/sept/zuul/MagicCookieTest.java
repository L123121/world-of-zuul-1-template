package cn.edu.whut.sept.zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 测试 MagicCookie 的物品属性与 Edible 约定。
 */
class MagicCookieTest
{
    @Test
    void cookieIsItemWithExpectedNameAndWeight()
    {
        MagicCookie cookie = new MagicCookie();

        assertEquals("cookie", cookie.getName());
        assertEquals(1, cookie.getWeight());
        assertTrue(cookie.getDescription().contains("magic cookie"));
    }

    @Test
    void cookieIsEdibleWithFixedBonus()
    {
        MagicCookie cookie = new MagicCookie();

        assertInstanceOf(Edible.class, cookie);
        assertEquals(5, MagicCookie.BONUS_WEIGHT);
        assertEquals(MagicCookie.BONUS_WEIGHT, cookie.getWeightBonus());
    }

    @Test
    void eatMessageMentionsCookie()
    {
        MagicCookie cookie = new MagicCookie();

        assertTrue(cookie.getEatMessage().contains("magic cookie"));
    }
}
