package cn.edu.whut.sept.zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 玩家。
 * <p>
 * 玩家保存姓名、当前所在房间、随身背包以及负重上限。
 * 背包中物品的总重量不得超过负重上限，上限可通过食用特定物品提升。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class Player
{
    /** 新玩家的默认负重上限（千克） */
    public static final int DEFAULT_MAX_WEIGHT = 10;

    /** 玩家姓名 */
    private final String name;

    /** 随身背包，按拾取顺序保存物品 */
    private final List<Item> inventory;

    /** 玩家当前所在房间 */
    private Room currentRoom;

    /** 当前负重上限（千克） */
    private int maxWeight;

    /**
     * 创建一个玩家，负重上限取默认值。
     *
     * @param name      玩家姓名
     * @param startRoom 出生房间
     */
    public Player(String name, Room startRoom)
    {
        this.name = name;
        this.currentRoom = startRoom;
        this.inventory = new ArrayList<>();
        this.maxWeight = DEFAULT_MAX_WEIGHT;
    }

    /**
     * 获取玩家姓名。
     *
     * @return 姓名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取玩家当前所在房间。
     *
     * @return 当前房间
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 将玩家移动到指定房间。
     *
     * @param room 目标房间
     */
    public void setCurrentRoom(Room room)
    {
        this.currentRoom = room;
    }

    /**
     * 获取当前负重上限。
     *
     * @return 负重上限（千克）
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 提升负重上限。
     *
     * @param bonus 增加量，必须为正数
     * @throws IllegalArgumentException 当增加量非正时抛出
     */
    public void increaseMaxWeight(int bonus)
    {
        if (bonus <= 0) {
            throw new IllegalArgumentException("负重增量必须为正数: " + bonus);
        }
        maxWeight += bonus;
    }

    /**
     * 计算背包中物品的总重量。
     *
     * @return 当前负重（千克）
     */
    public int getCarriedWeight()
    {
        int total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 判断玩家能否再装入指定物品。
     *
     * @param item 待判断的物品
     * @return 装入后总重量不超过上限时返回 {@code true}
     */
    public boolean canCarry(Item item)
    {
        return getCarriedWeight() + item.getWeight() <= maxWeight;
    }

    /**
     * 尝试将物品放入背包。
     *
     * @param item 待拾取的物品
     * @return 成功放入返回 {@code true}，超重返回 {@code false}
     */
    public boolean take(Item item)
    {
        if (!canCarry(item)) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    /**
     * 按名称在背包中查找物品。
     *
     * @param name 物品名称
     * @return 匹配的物品；背包中没有时返回 {@code null}
     */
    public Item findItem(String name)
    {
        for (Item item : inventory) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 按名称从背包中取出物品。
     *
     * @param name 物品名称
     * @return 被取出的物品；背包中没有时返回 {@code null}
     */
    public Item drop(String name)
    {
        Item item = findItem(name);
        if (item != null) {
            inventory.remove(item);
        }
        return item;
    }

    /**
     * 获取背包中当前的全部物品。
     *
     * @return 不可修改的物品列表视图，按拾取顺序排列
     */
    public List<Item> getInventory()
    {
        return Collections.unmodifiableList(inventory);
    }

    /**
     * 生成背包内容的描述文本，包含每件物品及总重量。
     *
     * @return 多行描述文本，末行为 {@code Total: 当前负重/上限kg}
     */
    public String describeInventory()
    {
        StringBuilder sb = new StringBuilder();
        sb.append("You are carrying:");
        if (inventory.isEmpty()) {
            sb.append(" (nothing)");
        } else {
            for (Item item : inventory) {
                sb.append("\n  ").append(item).append(" - ").append(item.getDescription());
            }
        }
        sb.append("\nTotal: ").append(getCarriedWeight()).append("/").append(maxWeight).append("kg");
        return sb.toString();
    }
}
