package cn.edu.whut.sept.zuul;

/**
 * 无法识别的命令。
 * <p>
 * 当用户输入的第一个词不存在于 {@link CommandWords} 中时，{@link Parser} 返回本类实例。
 * 执行时输出无法识别提示并让游戏继续，对应原 {@code Game.processCommand(Command)}
 * 中的未知命令分支。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class UnknownCommand extends Command
{
    /**
     * 创建未知命令对象。
     */
    public UnknownCommand()
    {
    }

    /**
     * 执行未知命令：输出无法识别提示。
     *
     * @param game 当前游戏实例，本命令不使用
     * @return 恒为 {@code false}
     */
    @Override
    public boolean execute(Game game)
    {
        System.out.println("I don't know what you mean...");
        return false;
    }
}
