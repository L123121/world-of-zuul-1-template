package cn.edu.whut.sept.zuul;

/**
 * 游戏命令的抽象基类。
 * <p>
 * 每条合法命令对应一个子类（{@link GoCommand}、{@link HelpCommand}、{@link QuitCommand}），
 * 子类在 {@link #execute(Game)} 中实现该命令的具体行为；无法识别的输入由
 * {@link UnknownCommand} 处理。命令对象由 {@link CommandWords} 创建并注册，
 * {@link Parser} 每次解析后填入第二个词，{@link Game} 的主循环调用 {@code execute} 执行。
 * </p>
 * <p>
 * 与原版相比，本类不再只是数据载体，而是“一条命令做什么”的多态入口：
 * 新增命令只需增加一个子类并在 {@link CommandWords} 中注册，无需修改主控类。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 1024002524（重构为命令类层次结构）
 * @version 1.0
 */
public abstract class Command
{
    /** 命令的第二个词，用于指定方向等附加参数；未提供时为 {@code null} */
    private String secondWord;

    /**
     * 创建一个未携带第二个词的命令对象。
     */
    protected Command()
    {
        secondWord = null;
    }

    /**
     * 获取命令的第二个词。
     *
     * @return 第二个词；未提供时返回 {@code null}
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 设置命令的第二个词。
     * <p>
     * 解析器每次解析输入后都会调用本方法；未提供第二个词时传入 {@code null}，
     * 以清除命令对象上一次解析残留的值。
     * </p>
     *
     * @param secondWord 第二个词，未提供时传入 {@code null}
     */
    public void setSecondWord(String secondWord)
    {
        this.secondWord = secondWord;
    }

    /**
     * 判断命令是否带有第二个词。
     *
     * @return 带有第二个词时返回 {@code true}
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }

    /**
     * 执行本命令。
     *
     * @param game 当前游戏实例，命令通过它访问和修改游戏状态
     * @return 本次命令执行后游戏应当结束则返回 {@code true}，否则返回 {@code false}
     */
    public abstract boolean execute(Game game);
}
