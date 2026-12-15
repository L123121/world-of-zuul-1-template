package cn.edu.whut.sept.zuul;

/**
 * 游戏中的可拾取物品。
 * <p>
 * 每个物品具有名称、描述和重量三个属性。名称用于在命令中指定该物品，
 * 同一房间内应避免重名；重量以千克为单位，用于背包负重计算。
 * </p>
 *
 * @author 1024002524
 * @version 1.0
 */
public class Item
{
    /** 物品名称，用作拿起、丢弃等命令的参数 */
    private final String name;

    /** 物品的详细描述 */
    private final String description;

    /** 物品重量（千克），非负 */
    private final int weight;

    /**
     * 创建一个物品。
     *
     * @param name        物品名称，不可为空白
     * @param description 物品的详细描述
     * @param weight      物品重量（千克），不能为负数
     * @throws IllegalArgumentException 名称为空或重量为负数时抛出
     */
    public Item(String name, String description, int weight)
    {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("物品名称不能为空");
        }
        if (weight < 0) {
            throw new IllegalArgumentException("物品重量不能为负数: " + weight);
        }
        this.name = name;
        this.description = description;
        this.weight = weight;
    }

    /**
     * 获取物品名称。
     *
     * @return 物品名称
     */
    public String getName()
    {
        return name;
    }

    /**
     * 获取物品描述。
     *
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 获取物品重量。
     *
     * @return 重量（千克）
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 返回物品的简短展示形式，形如 {@code cookie(1kg)}，用于物品清单输出。
     *
     * @return 名称加重量括号的展示字符串
     */
    @Override
    public String toString()
    {
        return name + "(" + weight + "kg)";
    }
}
