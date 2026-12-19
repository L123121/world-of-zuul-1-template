package cn.edu.whut.sept.zuul;

/**
 * {@code take} 命令：拾取当前房间内的指定物品。
 * <p>
 * 第二个词为物品名称。拾取前校验负重：装入后总重量超过玩家负重上限时
 * 拒绝拾取并给出当前负重情况；拾取成功后物品从房间移入玩家背包。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class TakeCommand extends Command
{
    /**
     * 创建 take 命令对象。
     */
    public TakeCommand()
    {
    }

    /**
     * 执行拾取命令。
     *
     * @param game 当前游戏实例，通过它访问当前房间与玩家背包
     * @return 恒为 {@code false}
     */
    @Override
    public boolean execute(Game game)
    {
        if (!hasSecondWord()) {
            System.out.println("Take what?");
            return false;
        }

        String itemName = getSecondWord();
        Room room = game.getCurrentRoom();
        Player player = game.getPlayer();
        Item item = room.findItem(itemName);

        if (item == null) {
            System.out.println("There is no " + itemName + " here.");
            return false;
        }

        if (!player.canCarry(item)) {
            System.out.println("You cannot carry any more: " + itemName + " weighs "
                    + item.getWeight() + "kg, and you are already carrying "
                    + player.getCarriedWeight() + "/" + player.getMaxWeight() + "kg.");
            return false;
        }

        room.removeItem(itemName);
        player.take(item);
        System.out.println("You pick up the " + item + ".");
        return false;
    }
}
