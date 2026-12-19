package cn.edu.whut.sept.zuul;

/**
 * {@code eat} 命令：吃掉可食用物品。
 * <p>
 * 第二个词为物品名称。既可以从背包中取用，也可以直接吃掉当前房间地面上的物品，
 * 这样即使玩家已经达到负重上限，仍能吃到地上的魔法饼干，不会出现
 * “拿不起也吃不到”的死结。本命令仅对实现了 {@link Edible} 接口的物品生效，
 * 吃掉后按约定提升玩家的负重上限。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class EatCommand extends Command
{
    /**
     * 创建 eat 命令对象。
     */
    public EatCommand()
    {
    }

    /**
     * 执行进食命令：优先从背包查找物品，找不到再查当前房间地面。
     *
     * @param game 当前游戏实例，通过它访问玩家背包与当前房间
     * @return 恒为 {@code false}
     */
    @Override
    public boolean execute(Game game)
    {
        if (!hasSecondWord()) {
            System.out.println("Eat what?");
            return false;
        }

        String itemName = getSecondWord();
        Player player = game.getPlayer();
        Room room = game.getCurrentRoom();

        Item item = player.findItem(itemName);
        boolean onGround = false;
        if (item == null) {
            item = room.findItem(itemName);
            onGround = true;
        }

        if (item == null) {
            System.out.println("You cannot find any " + itemName + " here.");
            return false;
        }

        if (!(item instanceof Edible edible)) {
            System.out.println(itemName + " is not edible.");
            return false;
        }

        if (onGround) {
            room.removeItem(itemName);
        } else {
            player.drop(itemName);
        }

        player.increaseMaxWeight(edible.getWeightBonus());
        System.out.println(edible.getEatMessage());
        System.out.println("Your carrying capacity is now " + player.getMaxWeight() + "kg.");
        return false;
    }
}
