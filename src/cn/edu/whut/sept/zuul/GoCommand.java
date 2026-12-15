package cn.edu.whut.sept.zuul;

/**
 * {@code go} 命令：沿指定方向移动到相邻房间。
 * <p>
 * 第二个词为方向名（如 {@code go east}）。未给出方向或该方向没有出口时输出提示，
 * 玩家留在原房间；移动成功后输出新房间的完整描述。本命令逻辑由原
 * {@code Game.goRoom()} 迁移而来，行为保持不变。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class GoCommand extends Command
{
    /**
     * 创建 go 命令对象。
     */
    public GoCommand()
    {
    }

    /**
     * 执行移动命令。
     *
     * @param game 当前游戏实例，通过它读取当前房间并更新所在房间
     * @return 恒为 {@code false}，移动不结束游戏
     */
    @Override
    public boolean execute(Game game)
    {
        if(!hasSecondWord()) {
            // if there is no second word, we don't know where to go...
            System.out.println("Go where?");
            return false;
        }

        String direction = getSecondWord();

        // Try to leave current room.
        Room nextRoom = game.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else {
            game.setCurrentRoom(nextRoom);
            System.out.println(nextRoom.getLongDescription());
        }
        return false;
    }
}
