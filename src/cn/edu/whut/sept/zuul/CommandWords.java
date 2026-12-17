package cn.edu.whut.sept.zuul;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 命令词表。
 * <p>
 * 保存命令词到命令对象的映射：{@link Parser} 按命令词查找对应的命令对象，
 * {@link HelpCommand} 通过 {@link #showAll()} 列出全部合法命令词。
 * 使用 {@link LinkedHashMap} 保持注册顺序，使 help 的输出顺序稳定可预期。
 * </p>
 * <p>
 * 新增命令时只需在构造器中注册一行映射，无需修改主控类的分派逻辑。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 1024002524（重构为命令对象映射）
 * @version 1.0
 */
public class CommandWords
{
    /** 命令词到命令对象的映射，迭代顺序与注册顺序一致 */
    private final Map<String, Command> commands;

    /**
     * 注册游戏支持的全部命令。
     */
    public CommandWords()
    {
        commands = new LinkedHashMap<>();
        commands.put("go", new GoCommand());
        commands.put("back", new BackCommand());
        commands.put("look", new LookCommand());
        commands.put("take", new TakeCommand());
        commands.put("drop", new DropCommand());
        commands.put("items", new ItemsCommand());
        commands.put("eat", new EatCommand());
        commands.put("help", new HelpCommand(this));
        commands.put("quit", new QuitCommand());
    }

    /**
     * 按命令词查找对应的命令对象。
     *
     * @param word 命令词，可为 {@code null}
     * @return 对应的命令对象；命令词未注册或为 {@code null} 时返回 {@code null}
     */
    public Command get(String word)
    {
        if (word == null) {
            return null;
        }
        return commands.get(word);
    }

    /**
     * 在终端打印全部合法命令词，供 help 命令向玩家展示。
     */
    public void showAll()
    {
        for (String command : commands.keySet()) {
            System.out.print(command + "  ");
        }
        System.out.println();
    }
}
