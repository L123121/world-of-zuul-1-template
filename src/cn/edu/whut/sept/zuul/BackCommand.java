package cn.edu.whut.sept.zuul;

/**
 * {@code back} 命令：沿来路退回上一个房间。
 * <p>
 * 使用 {@link Game} 中的移动历史栈保存完整路径，因此可以连续使用 {@code back}
 * 逐层回退，直至回到起点；每次 {@code go} 移动时压栈，回退时出栈。
 * 本命令不接受第二个词。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class BackCommand extends Command
{
    /**
     * 创建 back 命令对象。
     */
    public BackCommand()
    {
    }

    /**
     * 执行回退命令：退回到上一个房间并输出其完整描述。
     *
     * @param game 当前游戏实例，通过它读取移动历史并更新所在房间
     * @return 恒为 {@code false}
     */
    @Override
    public boolean execute(Game game)
    {
        if (hasSecondWord()) {
            System.out.println("Back takes no argument.");
            return false;
        }

        Room previous = game.goBack();
        if (previous == null) {
            System.out.println("You are already at the start; there is nowhere to go back to.");
            return false;
        }

        System.out.println("You retrace your steps.");
        System.out.println(previous.getLongDescription());
        return false;
    }
}
