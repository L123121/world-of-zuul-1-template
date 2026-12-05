package cn.edu.whut.sept.zuul;

/**
 * 合法命令词表。
 * <p>
 * 维护游戏当前支持的全部命令词，并向解析器与帮助信息提供查询和展示能力。
 * 新增命令时需同时修改本类的 {@code validCommands} 数组，以及
 * {@link Game#processCommand(Command)} 中的分派逻辑。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 1024002524（补充标注）
 * @version 1.0
 */
public class CommandWords
{
    /** 全部合法命令词；不属于此数组的输入将被视为无法识别 */
    private static final String[] validCommands = {
            "go", "quit", "help"
    };

    /**
     * 构造命令词表。
     * <p>
     * 命令词存放于静态常量数组，构造实例时无需额外初始化。
     * </p>
     */
    public CommandWords()
    {
        // nothing to do at the moment...
    }

    /**
     * 判断给定字符串是否为合法命令词。
     *
     * @param aString 待判断的词，可为 {@code null}
     * @return 属于合法命令词时返回 {@code true}
     */
    public boolean isCommand(String aString)
    {
        for(int i = 0; i < validCommands.length; i++) {
            if(validCommands[i].equals(aString))
                return true;
        }
        return false;
    }

    /**
     * 在终端打印全部合法命令词，供 help 命令向玩家展示。
     */
    public void showAll()
    {
        for(String command: validCommands) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
