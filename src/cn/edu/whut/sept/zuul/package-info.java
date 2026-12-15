/**
 * World of Zuul 文本冒险游戏的核心实现。
 * <p>
 * 本包包含游戏的入口、主控流程、命令解析与游戏世界模型。各类职责如下：
 * </p>
 * <ul>
 *   <li>{@link Main}：程序入口，创建并启动游戏</li>
 *   <li>{@link Game}：主控类，负责搭建房间、驱动命令循环</li>
 *   <li>{@link Parser}：把用户输入切分为命令词并查找对应的 {@link Command}</li>
 *   <li>{@link CommandWords}：维护命令词到 {@link Command} 对象的映射</li>
 *   <li>{@link Command}：命令抽象基类，声明 {@link Command#execute(Game)}</li>
 *   <li>{@link GoCommand}、{@link HelpCommand}、{@link QuitCommand}：各具体命令</li>
 *   <li>{@link UnknownCommand}：无法识别的输入</li>
 *   <li>{@link Room}：游戏世界中的房间及其出口</li>
 * </ul>
 *
 * @author Michael Kölling and David J. Barnes
 * @author 1024002524（补充标注）
 * @version 1.0
 */
package cn.edu.whut.sept.zuul;
