package cn.edu.whut.sept.zuul;

/**
 * {@code help} 命令：打印游戏帮助信息及全部合法命令词。
 * <p>
 * 命令词列表取自构造时传入的 {@link CommandWords}，保证帮助信息中列出的命令
 * 与实际注册的命令一致。本命令逻辑由原 {@code Game.printHelp()} 迁移而来。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class HelpCommand extends Command
{
    /** 用于列出全部合法命令词的命令词表 */
    private final CommandWords commandWords;

    /**
     * 创建帮助命令。
     *
     * @param commandWords 游戏使用的命令词表
     */
    public HelpCommand(CommandWords commandWords)
    {
        this.commandWords = commandWords;
    }

    /**
     * 执行帮助命令：输出引导语并列出全部合法命令词。
     *
     * @param game 当前游戏实例，本命令不使用
     * @return 恒为 {@code false}
     */
    @Override
    public boolean execute(Game game)
    {
        System.out.println("You are lost. You are alone. You wander");
        System.out.println("around at the university.");
        System.out.println();
        System.out.println("Your command words are:");
        commandWords.showAll();
        return false;
    }
}
