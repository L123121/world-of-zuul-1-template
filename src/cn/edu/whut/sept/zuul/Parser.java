package cn.edu.whut.sept.zuul;

import java.util.Scanner;

/**
 * 命令解析器。
 * <p>
 * 负责从标准输入读取一行文本，按空白字符切分为命令词与第二个词，
 * 在命令词表中查找对应的 {@link Command} 对象并填入第二个词；
 * 命令词无法识别时返回 {@link UnknownCommand} 实例。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 1024002524（补充标注）
 * @version 1.0
 */
public class Parser
{
    /** 合法命令词表，用于按命令词查找命令对象 */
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
     * 以第一个词在命令词表中查找命令对象，找到则填入第二个词后返回，
     * 否则返回 {@link UnknownCommand} 实例，使主控循环能够提示用户重新输入。
     * </p>
     *
     * @return 解析得到的命令对象；命令词无法识别时为 {@link UnknownCommand} 实例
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

        Command command = commands.get(word1);
        if(command == null) {
            return new UnknownCommand();
        }
        command.setSecondWord(word2);
        return command;
    }

    /**
     * 输出全部合法命令词，供游戏的帮助信息使用。
     */
    public void showCommands()
    {
        commands.showAll();
    }
}
