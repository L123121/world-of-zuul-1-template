package cn.edu.whut.sept.zuul;

/**
 * 游戏命令。
 * <p>
 * 该类是命令的数据载体，保存解析器从用户输入中切分出的命令词与第二个词。
 * 本类只负责数据存取与状态判断，不含任何执行逻辑；命令的实际执行由
 * {@link Game#processCommand(Command)} 依据命令词分派完成。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 1024002524（补充标注）
 * @version 1.0
 */
public class Command
{
    /** 命令词，如 go、quit、help；输入无法识别时为 {@code null} */
    private String commandWord;

    /** 命令的第二个词，用于指定方向等附加参数；未提供时为 {@code null} */
    private String secondWord;

    /**
     * 创建一个命令对象。
     *
     * @param firstWord  命令词，无法识别时传入 {@code null}
     * @param secondWord 第二个词，未提供时传入 {@code null}
     */
    public Command(String firstWord, String secondWord)
    {
        commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 获取命令词。
     *
     * @return 命令词；命令无法识别时返回 {@code null}
     */
    public String getCommandWord()
    {
        return commandWord;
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
     * 判断该命令是否无法被识别。
     * <p>
     * 解析器在遇到不认识的命令词时会构造命令词为 {@code null} 的对象，
     * 主控类据此决定是否提示用户重新输入。
     * </p>
     *
     * @return 命令词为 {@code null} 时返回 {@code true}
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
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
}
