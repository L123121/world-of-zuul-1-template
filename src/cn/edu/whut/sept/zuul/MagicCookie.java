package cn.edu.whut.sept.zuul;

/**
 * 魔法饼干。
 * <p>
 * 散落在校园各处的特殊物品，玩家吃掉后永久提升负重上限。
 * 作为 {@link Item} 的子类，它可以像普通物品一样被查看、拾取与丢弃；
 * 同时实现了 {@link Edible} 接口，可被 {@code eat} 命令吃掉。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class MagicCookie extends Item implements Edible
{
    /** 吃掉一块魔法饼干提升的负重上限（千克） */
    public static final int BONUS_WEIGHT = 5;

    /**
     * 创建一个魔法饼干：名称为 cookie，重量 1kg。
     */
    public MagicCookie()
    {
        super("cookie", "a still-warm magic cookie", 1);
    }

    /**
     * 获取吃掉本物品后提升的负重上限。
     *
     * @return 负重增量（千克）
     */
    @Override
    public int getWeightBonus()
    {
        return BONUS_WEIGHT;
    }

    /**
     * 获取吃掉本物品时的提示信息。
     *
     * @return 提示文本
     */
    @Override
    public String getEatMessage()
    {
        return "You eat the magic cookie. A warm feeling spreads through you.";
    }
}
