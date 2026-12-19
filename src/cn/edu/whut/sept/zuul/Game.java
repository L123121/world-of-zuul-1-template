package cn.edu.whut.sept.zuul;

import java.util.ArrayDeque;
import java.util.Deque;

/**
 * 该类是“World-of-Zuul”应用程序的主类。
 * 《World of Zuul》是一款简单的文本冒险游戏。用户可以在一些房间组成的迷宫中探险。
 * 你们可以通过扩展该游戏的功能使它更有趣!.
 *
 * 如果想开始执行这个游戏，用户需要创建Game类的一个实例并调用“play”方法。
 *
 * Game类的实例将创建并初始化所有其他类:它创建所有房间，并将它们连接成迷宫，在房间中放置物品；
 * 它创建解析器接收用户输入，将输入解析为命令对象后交给对应的命令子类执行。
 *
 * 命令的分派由 {@link Command} 的子类完成：主循环只负责取得命令并调用
 * {@link Command#execute(Game)}，不再按命令词逐个判断。
 *
 * 玩家状态（所在房间、随身背包与负重上限）由 {@link Player} 保存，
 * 命令对象通过 {@link #getPlayer()} 访问。玩家的移动路径记录在历史栈中，
 * 供 {@code back} 命令逐层回退。
 *
 * @author  Michael Kölling and David J. Barnes
 * @version 1.0
 */
public class Game
{
    private Parser parser;
    private Player player;
    private final Deque<Room> history;

    /**
     * 创建游戏，初始化房间、玩家、移动历史与解析器.
     */
    public Game()
    {
        history = new ArrayDeque<>();
        createRooms();
        parser = new Parser();
    }

    /**
     * 创建所有房间对象、连接其出口并在房间内放置物品，用以构建迷宫.
     */
    private void createRooms()
    {
        Room outside, theater, pub, lab, office;

        // create the rooms
        outside = new Room("outside the main entrance of the university");
        theater = new Room("in a lecture theater");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");

        // initialise room exits
        outside.setExit("east", theater);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theater.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("north", outside);
        lab.setExit("east", office);

        office.setExit("west", lab);

        // place items in the rooms
        outside.addItem(new Item("umbrella", "a black umbrella someone left behind", 2));
        theater.addItem(new Item("notes", "a stack of lecture notes", 1));
        pub.addItem(new Item("beer", "a pint of campus ale", 1));
        lab.addItem(new Item("keyboard", "a mechanical keyboard", 3));
        lab.addItem(new Item("monitor", "a heavy CRT monitor", 8));
        office.addItem(new Item("textbook", "a worn textbook on software engineering", 4));
        office.addItem(new MagicCookie());

        player = new Player("freshman", outside);  // start game outside
    }

    /**
     *  游戏主控循环：反复读取命令并交给命令对象执行，直到某条命令请求退出为止.
     */
    public void play()
    {
        printWelcome();

        // Enter the main command loop.  Here we repeatedly read commands and
        // execute them until the game is over.

        boolean finished = false;
        while (! finished) {
            Command command = parser.getCommand();
            finished = command.execute(this);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 向用户输出欢迎信息.
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println("Type 'help' if you need help.");
        System.out.println();
        System.out.println(player.getCurrentRoom().getLongDescription());
    }

    /**
     * 获取玩家当前所在的房间.
     * @return 当前房间对象.
     */
    public Room getCurrentRoom()
    {
        return player.getCurrentRoom();
    }

    /**
     * 直接设置玩家当前所在的房间，不记录移动历史.
     * <p>
     * 普通移动应调用 {@link #moveTo(Room)} 以保留 back 回退能力；
     * 本方法仅供不需要回退的场景使用.
     * </p>
     * @param room 目标房间对象.
     */
    public void setCurrentRoom(Room room)
    {
        player.setCurrentRoom(room);
    }

    /**
     * 将玩家移动到目标房间，并把原房间压入移动历史栈.
     * @param room 目标房间对象.
     */
    public void moveTo(Room room)
    {
        history.push(player.getCurrentRoom());
        player.setCurrentRoom(room);
    }

    /**
     * 沿移动历史栈回退到上一个房间.
     * @return 回退后所在的房间；已在起点（历史为空）时返回 {@code null}.
     */
    public Room goBack()
    {
        if (history.isEmpty()) {
            return null;
        }
        Room previous = history.pop();
        player.setCurrentRoom(previous);
        return previous;
    }

    /**
     * 获取当前玩家对象.
     * @return 玩家对象.
     */
    public Player getPlayer()
    {
        return player;
    }
}
