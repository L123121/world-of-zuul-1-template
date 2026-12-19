package cn.edu.whut.sept.zuul;

/**
 * {@code look} 命令：查看当前房间的完整信息。
 * <p>
 * 输出当前房间的描述、各方向出口以及地面上的物品清单（没有物品时不显示物品段）。
 * 本命令不接受第二个词，多余参数会得到提示。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class LookCommand extends Command
{
    /**
     * 创建 look 命令对象。
     */
    public LookCommand()
    {
    }

    /**
     * 执行查看命令：输出当前房间的完整描述。
     *
     * @param game 当前游戏实例，通过它读取当前房间
     * @return 恒为 {@code false}
     */
    @Override
    public boolean execute(Game game)
    {
        if (hasSecondWord()) {
            System.out.println("Look what?");
            return false;
        }
        System.out.println(game.getCurrentRoom().getLongDescription());
        return false;
    }
}
