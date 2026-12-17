package cn.edu.whut.sept.zuul;

/**
 * 可食用物品的统一约定。
 * <p>
 * 实现该接口的物品可以被玩家的 {@code eat} 命令吃掉，
 * 吃掉后按 {@link #getWeightBonus()} 提升玩家的负重上限。
 * 命令层只依赖本接口，不依赖具体物品类型，新增食物无需修改命令代码。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public interface Edible
{
    /**
     * 吃掉该物品后为玩家增加的负重上限。
     *
     * @return 增加的负重值（千克），正数表示上限提高
     */
    int getWeightBonus();

    /**
     * 吃掉该物品时输出给玩家的提示信息。
     *
     * @return 提示文本
     */
    String getEatMessage();
}
