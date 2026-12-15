package cn.edu.whut.sept.zuul;

/**
 * {@code drop} 命令：把背包中的指定物品放回当前房间。
 * <p>
 * 第二个词为物品名称。物品必须位于玩家背包中，丢弃后放入当前房间地面。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class DropCommand extends Command
{
    /**
     * 创建 drop 命令对象。
     */
    public DropCommand()
    {
    }

    /**
     * 执行丢弃命令。
     *
     * @param game 当前游戏实例，通过它访问玩家背包与当前房间
     * @return 恒为 {@code false}
     */
    @Override
    public boolean execute(Game game)
    {
        if (!hasSecondWord()) {
            System.out.println("Drop what?");
            return false;
        }

        String itemName = getSecondWord();
        Item item = game.getPlayer().drop(itemName);

        if (item == null) {
            System.out.println("You are not carrying " + itemName + ".");
            return false;
        }

        game.getCurrentRoom().addItem(item);
        System.out.println("You drop the " + item + ".");
        return false;
    }
}
