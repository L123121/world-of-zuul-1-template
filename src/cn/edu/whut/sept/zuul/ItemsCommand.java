package cn.edu.whut.sept.zuul;

/**
 * {@code items} 命令：列出当前房间的物品与玩家背包内容。
 * <p>
 * 同时给出房间物品总重量和玩家当前负重与上限，便于判断是否需要丢弃物品。
 * 本命令不接受第二个词。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class ItemsCommand extends Command
{
    /**
     * 创建 items 命令对象。
     */
    public ItemsCommand()
    {
    }

    /**
     * 执行物品清单命令：输出房间物品清单与总重量，以及背包物品清单与负重。
     *
     * @param game 当前游戏实例，通过它读取当前房间与玩家背包
     * @return 恒为 {@code false}
     */
    @Override
    public boolean execute(Game game)
    {
        if (hasSecondWord()) {
            System.out.println("Items takes no argument.");
            return false;
        }

        Room room = game.getCurrentRoom();
        StringBuilder sb = new StringBuilder();
        sb.append("Items in this room:");
        if (room.getItems().isEmpty()) {
            sb.append(" (none)");
        } else {
            for (Item item : room.getItems()) {
                sb.append("\n  ").append(item).append(" - ").append(item.getDescription());
            }
        }
        sb.append("\nTotal weight here: ").append(room.getTotalWeight()).append("kg");
        System.out.println(sb);

        System.out.println(game.getPlayer().describeInventory());
        return false;
    }
}
