package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;

/**
 * 游戏中的房间。
 * <p>
 * 每个房间保存一段描述文本、若干出口和散落在地面上的物品。出口以方向名为键、
 * 相邻房间为值存放在映射中，因此房间之间构成网状结构，玩家可沿出口在不同房间
 * 之间移动；物品按放入顺序保存在列表中，数量不限，可按名称查找与移除。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 1024002524（补充标注，扩充物品容器）
 * @version 1.0
 */
public class Room
{
    /** 房间描述，如 "in a computing lab"，用于向玩家输出当前位置 */
    private final String description;

    /** 出口表：方向名（east、south 等）到相邻房间的映射 */
    private final HashMap<String, Room> exits;

    /** 房间内的物品列表，按放入顺序排列，数量不限 */
    private final List<Item> items;

    /**
     * 创建一个房间。
     *
     * @param description 房间的描述文本
     */
    public Room(String description)
    {
        this.description = description;
        exits = new HashMap<>();
        items = new ArrayList<>();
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
     * 获取房间的完整描述，包含描述文本、全部出口方向以及地面上的物品清单。
     * <p>
     * 玩家进入房间或执行查看操作时输出该文本；房间内没有物品时不输出物品段。
     * </p>
     *
     * @return 由描述行、出口行（有物品时还有物品行）组成的多行文本
     */
    public String getLongDescription()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("You are ").append(description).append(".\n");
        sb.append(getExitString());
        if (!items.isEmpty()) {
            sb.append("\n").append(getItemString());
        }
        return sb.toString();
    }

    /**
     * 向房间内放入一件物品。
     *
     * @param item 待放入的物品
     */
    public void addItem(Item item)
    {
        items.add(item);
    }

    /**
     * 按名称查找房间内的物品。
     *
     * @param name 物品名称
     * @return 名称匹配的物品；房间内没有该物品时返回 {@code null}
     */
    public Item findItem(String name)
    {
        for (Item item : items) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称从房间内移除一件物品。
     *
     * @param name 物品名称
     * @return 被移除的物品；房间内没有该物品时返回 {@code null}
     */
    public Item removeItem(String name)
    {
        Item item = findItem(name);
        if (item != null) {
            items.remove(item);
        }
        return item;
    }

    /**
     * 获取房间内当前的全部物品。
     *
     * @return 不可修改的物品列表视图，按放入顺序排列
     */
    public List<Item> getItems()
    {
        return Collections.unmodifiableList(items);
    }

    /**
     * 计算房间内全部物品的总重量。
     *
     * @return 总重量（千克）
     */
    public int getTotalWeight()
    {
        int total = 0;
        for (Item item : items) {
            total += item.getWeight();
        }
        return total;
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

    /**
     * 拼接全部出口方向的展示文本。
     *
     * @return 以 "Exits:" 开头、各方向以空格分隔的文本
     */
    private String getExitString()
    {
        StringBuilder sb = new StringBuilder("Exits:");
        for (String exit : exits.keySet()) {
            sb.append(" ").append(exit);
        }
        return sb.toString();
    }

    /**
     * 拼接房间内全部物品的展示文本。
     *
     * @return 以 "Items:" 开头、各物品以空格分隔的文本
     */
    private String getItemString()
    {
        StringBuilder sb = new StringBuilder("Items:");
        for (Item item : items) {
            sb.append(" ").append(item);
        }
        return sb.toString();
    }
}
