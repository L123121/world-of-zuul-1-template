package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 命令解析器。
 * <p>
 * 负责从标准输入读取一行文本，按空白字符切分为命令词与第二个词，
 * 校验命令词是否合法，并构造出供主控类执行的 {@link Command} 对象。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 1024002524（补充标注）
 * @version 1.0
 */
public class Parser
{
    /** 合法命令词表，用于校验输入的第一个词 */
    private CommandWords commands;

    /** 标准输入读取器，每次解析读取一行 */
    private Scanner reader;

    /**
     * 构造解析器，初始化命令词表与标准输入读取器。
     */
    public Parser()
    {
        commands = new CommandWords();
        reader = new Scanner(System.in);
    }

    /**
     * 读取并解析用户输入的一行命令。
     * <p>
     * 处理流程：先输出提示符，读取一行文本，按空白切分为最多两个词；
     * 若第一个词在命令词表中，则以其构造命令对象，否则以 {@code null}
     * 作为命令词，使主控类能够识别出无法理解的输入。
     * </p>
     *
     * @return 解析得到的命令对象，命令词无法识别时其 commandWord 为 {@code null}
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if(tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if(tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }

        if(commands.isCommand(word1)) {
            return new Command(word1, word2);
        }
        else {
            return new Command(null, word2);
        }
    }

    /**
     * 输出全部合法命令词，供游戏的帮助信息使用。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
