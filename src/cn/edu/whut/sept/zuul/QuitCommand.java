package cn.edu.whut.sept.zuul;

/**
 * {@code quit} 命令：退出游戏。
 * <p>
 * 仅当命令不带第二个词时允许退出；带有额外参数（如 {@code quit now}）时输出提示
 * 并留在游戏中。本命令逻辑由原 {@code Game.quit(Command)} 迁移而来。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class QuitCommand extends Command
{
    /**
     * 创建 quit 命令对象。
     */
    public QuitCommand()
    {
    }

    /**
     * 执行退出命令。
     *
     * @param game 当前游戏实例，本命令不使用
     * @return 请求退出时返回 {@code true}；带有第二个词时返回 {@code false}
     */
    @Override
    public boolean execute(Game game)
    {
        if(hasSecondWord()) {
            System.out.println("Quit what?");
            return false;
        }
        else {
            return true;  // signal that we want to quit
        }
    }
}
