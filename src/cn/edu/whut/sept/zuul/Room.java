package cn.edu.whut.sept.zuul;

import java.util.Set;
import java.util.HashMap;

/**
 * 游戏中的房间。
 * <p>
 * 每个房间保存一段描述文本和若干出口。出口以方向名为键、
 * 相邻房间为值存放在映射中，因此房间之间构成网状结构，
 * 玩家可沿出口在不同房间之间移动。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 1024002524（补充标注）
 * @version 1.0
 */
public class Room
{
    /** 房间描述，如 "in a computing lab"，用于向玩家输出当前位置 */
    private String description;

    /** 出口表：方向名（east、south 等）到相邻房间的映射 */
    private HashMap<String, Room> exits;

    /**
     * 创建一个房间。
     *
     * @param description 房间的描述文本
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
    }

    /**
     * 为一个方向设置相邻房间。
     *
     * @param direction 方向名，如 east、west
     * @param neighbor  该方向上的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        exits.put(direction, neighbor);
    }

    /**
     * 获取房间的简短描述。
     *
     * @return 描述文本
     */
    public String getShortDescription()
    {
        return description;
    }

    /**
     * 获取房间的完整描述，包含描述文本与全部出口方向。
     * <p>
     * 玩家进入房间或执行查看操作时输出该文本。
     * </p>
     *
     * @return 由描述行与出口行组成的多行文本
     */
    public String getLongDescription()
    {
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 拼接全部出口方向的展示文本。
     *
     * @return 以 "Exits:" 开头、各方向以空格分隔的文本
     */
    private String getExitString()
    {
        String returnString = "Exits:";
        Set<String> keys = exits.keySet();
        for(String exit : keys) {
            returnString += " " + exit;
        }
        return returnString;
    }

    /**
     * 获取指定方向上的相邻房间。
     *
     * @param direction 方向名
     * @return 相邻房间；该方向没有出口时返回 {@code null}
     */
    public Room getExit(String direction)
    {
        return exits.get(direction);
    }
}
