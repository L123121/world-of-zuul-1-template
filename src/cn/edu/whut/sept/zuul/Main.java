package cn.edu.whut.sept.zuul;

/**
 * 程序入口。
 * <p>
 * 创建游戏实例并启动主循环，本类不包含任何游戏逻辑。
 * </p>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 1024002524（补充标注）
 * @version 1.0
 */
public class Main {

    /**
     * 本类仅提供程序入口，不允许创建实例。
     */
    private Main() {
    }

    /**
     * 创建游戏并开始运行。
     *
     * @param args 命令行参数，本程序不使用
     */
    public static void main(String[] args) {
        Game game = new Game();
        game.play();
    }
}
