# 软件工程实践1 报告

> 姓名：李嘉俊　学号：1024002524　班级：软件 2402
> 项目仓库：https://github.com/L123121/world-of-zuul-1-template

## 一、样例工程代码结构分析

### 1.1 类的职责划分

样例工程共 6 个类，340 行代码，职责划分如下：

| 类 | 职责 | 关键成员 |
|---|---|---|
| `Main` | 程序入口，创建 `Game` 并启动 | `main()` |
| `Game` | 游戏主控：创建房间、连接出口、驱动命令循环、执行具体命令 | 字段 `parser`、`currentRoom`；方法 `play()` 及 5 个私有方法 |
| `Parser` | 把用户输入的字符串切分成命令词，转成 `Command` 对象 | 字段 `commands`、`reader`；方法 `getCommand()` |
| `CommandWords` | 维护合法命令词表，判断某词是否为合法命令 | 静态数组 `validCommands` |
| `Command` | 命令的数据载体，保存命令词与第二个词 | 字段 `commandWord`、`secondWord` |
| `Room` | 表示一个房间，保存描述与各方向出口 | 字段 `description`、`exits` |

### 1.2 UML 类图

```mermaid
classDiagram
    class Main {
        +main(String[] args)$
    }

    class Game {
        -Parser parser
        -Room currentRoom
        +Game()
        +play()
        -createRooms()
        -printWelcome()
        -processCommand(Command) boolean
        -printHelp()
        -goRoom(Command)
        -quit(Command) boolean
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +Parser()
        +getCommand() Command
        +showCommands()
    }

    class CommandWords {
        -String[] validCommands$
        +CommandWords()
        +isCommand(String) boolean
        +showAll()
    }

    class Command {
        -String commandWord
        -String secondWord
        +Command(String, String)
        +getCommandWord() String
        +getSecondWord() String
        +isUnknown() boolean
        +hasSecondWord() boolean
    }

    class Room {
        -String description
        -HashMap~String, Room~ exits
        +Room(String)
        +setExit(String, Room)
        +getShortDescription() String
        +getLongDescription() String
        -getExitString() String
        +getExit(String) Room
    }

    Main ..> Game : 创建并调用
    Game *-- Parser : 组合
    Game --> Room : 关联（当前所在房间）
    Parser *-- CommandWords : 组合
    Parser ..> Command : 依赖（创建实例并返回）
    Game ..> Command : 依赖（作为方法参数）
    Room --> Room : 自关联（出口指向相邻房间）
```

### 1.3 类之间关系的判定依据

**`Main ..> Game`（依赖）**
`main()` 中 `new Game()` 创建实例并调用 `play()`，方法执行结束后不再持有该实例，属于临时使用，画虚线。

**`Game *-- Parser`（组合）**
`Game` 持有 `parser` 字段，并在构造器中 `new Parser()`。`Parser` 只为 `Game` 服务，`Game` 对象销毁后解析器失去意义，生命周期一致，故为组合。

**`Game --> Room`（关联）**
`Game` 持有 `currentRoom` 字段，但其值是在 `createRooms()` 中创建房间后赋上的，且房间之间通过 `setExit` 相互引用。房间可以脱离「当前房间」这一身份独立存在，因此是关联而非组合。

**`Parser *-- CommandWords`（组合）**
与 `Game`–`Parser` 同理，`Parser` 构造时创建 `CommandWords`，后者仅为其服务。

**`Parser ..> Command`（依赖）**
`Parser` 没有 `Command` 类型的字段，只是在 `getCommand()` 方法中创建实例并返回，用完不负责其生命周期，故为依赖。

**`Game ..> Command`（依赖）**
`Command` 作为 `processCommand()`、`goRoom()`、`quit()` 的入参出现，`Game` 不持有其引用。

**`Room --> Room`（自关联）**
`Room` 的 `exits` 是一个 `HashMap<String, Room>`，值为相邻房间对象，形成房间之间的网状结构。

### 1.4 现有设计存在的问题

分析上述结构，可以识别出以下几处值得改进的地方：

1. **`Game` 类职责过重。** 它同时承担房间创建、主循环控制、命令分派和三类命令的具体实现，共 7 个方法。按单一职责原则，命令的具体执行逻辑不应由主控类承担。

2. **命令分派依赖 if-else 堆叠。** `processCommand()` 中通过 `commandWord` 依次比较字符串来决定执行哪条命令：

   ```java
   if (commandWord.equals("help")) {
       printHelp();
   } else if (commandWord.equals("go")) {
       goRoom(command);
   } else if (commandWord.equals("quit")) {
       wantToQuit = quit(command);
   }
   ```

   每新增一条命令就要在此处增加一个分支，方法会随命令数线性膨胀；且命令的实现散落在 `Game` 的多个私有方法中，新增命令还须改动主控类，违反开闭原则。

3. **命令词表与分派逻辑分散在两处。** `CommandWords` 中维护合法词数组，`Game` 中维护分派逻辑，新增命令须同时修改两个类，容易遗漏。

4. **注释覆盖不全。** 除 `Game` 外，其余 5 个类均无任何注释，不符合 javadoc 规范。

上述问题中，第 2、3 条将在第二章通过引入命令类层次结构解决。

## 二、命令分派重构

### 2.1 重构目标

第一章 1.4 指出的第 2、3 条问题集中在 `Game.processCommand()`：它按命令词字符串逐条 `if-else` 比较来分派命令，`goRoom()`、`quit()`、`printHelp()` 三个命令实现也堆在 `Game` 里。每新增一条命令，既要改 `Game` 的分支和私有方法，又要改 `CommandWords` 的词表数组，`Game` 会随命令数线性膨胀。

重构的目标是：**取消 if-else 分派，让每条命令成为独立的对象**，新增命令时只增加新类与注册行，`Game` 保持不变。

### 2.2 重构思路：命令类层次结构

采用命令模式（Command Pattern），把「一条命令做什么」从主控类搬进独立的命令对象，用多态调用 `command.execute(this)` 取代字符串比较：

| 角色 | 类 | 职责 |
|---|---|---|
| 命令抽象 | `Command` | 保存第二个词；声明抽象方法 `boolean execute(Game game)`，返回值表示游戏是否应当结束 |
| 具体命令 | `GoCommand`、`HelpCommand`、`QuitCommand` | 各实现一条命令的行为，分别接管原 `goRoom()`、`printHelp()`、`quit()` |
| 未知命令 | `UnknownCommand` | 接管原 `processCommand()` 中无法识别命令的分支 |
| 命令词表 | `CommandWords` | 用 `LinkedHashMap<String, Command>` 注册命令词到命令对象的映射，`get(word)` 按词查找 |
| 解析器 | `Parser` | 按命令词查表取得命令对象并填入第二个词；查不到时返回 `UnknownCommand` |
| 主控 | `Game` | 主循环只负责 `finished = command.execute(this)` |

设计取舍：

- **命令对象由 `CommandWords` 创建并复用**（每个命令词一个实例），解析器每次解析只改写它的 `secondWord`；未提供第二个词时写入 `null`，避免上一次的残留值影响下一次判断。命令对象本身无状态、执行过程不保留上下文，控制台游戏单线程使用，不需要每次创建新对象。
- **用 `LinkedHashMap` 而非 `HashMap`** 保存映射，使 `help` 输出的命令词顺序与注册顺序一致（`go  quit  help`），便于测试断言和用户阅读。
- **引入 `UnknownCommand`** 后，解析器对任何输入都能返回一个命令对象，主循环不再需要先判断 `isUnknown()`；未知输入的处理方式（打印提示、继续游戏）也收进了命令体系。
- **`execute(Game game)` 传入游戏实例**，命令通过 `game.getCurrentRoom()` / `game.setCurrentRoom()` 读写游戏状态，命令类本身不持有房间引用，不增加新的耦合。

### 2.3 重构后的类图

```mermaid
classDiagram
    class Command {
        <<abstract>>
        -String secondWord
        +getSecondWord() String
        +setSecondWord(String secondWord) void
        +hasSecondWord() boolean
        +execute(Game game)* boolean
    }

    class GoCommand {
        +execute(Game game) boolean
    }

    class HelpCommand {
        -CommandWords commandWords
        +execute(Game game) boolean
    }

    class QuitCommand {
        +execute(Game game) boolean
    }

    class UnknownCommand {
        +execute(Game game) boolean
    }

    class CommandWords {
        -Map~String, Command~ commands
        +get(String word) Command
        +showAll()
    }

    class Parser {
        -CommandWords commands
        -Scanner reader
        +getCommand() Command
        +showCommands()
    }

    class Game {
        -Parser parser
        -Room currentRoom
        +play()
        +getCurrentRoom() Room
        +setCurrentRoom(Room room) void
    }

    Command <|-- GoCommand : 继承
    Command <|-- HelpCommand : 继承
    Command <|-- QuitCommand : 继承
    Command <|-- UnknownCommand : 继承
    CommandWords o-- Command : 注册
    Parser *-- CommandWords : 组合
    Parser ..> Command : 查表返回
    Parser ..> UnknownCommand : 创建
    HelpCommand --> CommandWords : 列出命令词
    Command ..> Game : execute 参数
    Game *-- Parser : 组合
    Game --> Room : 关联
```

### 2.4 关键改动

**（1）`Command`：数据载体 → 抽象基类**

原 `Command` 只保存 `commandWord`、`secondWord` 两个字段和几个 getter。重构后去掉 `commandWord`（命令词已由 `CommandWords` 映射到具体子类，对象内部不再需要记录自己叫什么），保留第二个词的存取并新增 `setSecondWord()`，同时声明抽象方法 `execute(Game game)`。

**（2）新增四个命令子类**

| 子类 | 原来的位置 | 行为 |
|---|---|---|
| `GoCommand` | `Game.goRoom()` | 无方向提示 `Go where?`；无出口提示 `There is no door!`；成功则更新当前房间并输出新房间描述 |
| `HelpCommand` | `Game.printHelp()` | 输出引导语，并通过 `CommandWords.showAll()` 列出全部命令词 |
| `QuitCommand` | `Game.quit()` | 带第二个词提示 `Quit what?` 并继续；否则返回 `true` 请求退出 |
| `UnknownCommand` | `processCommand()` 的 `isUnknown()` 分支 | 输出 `I don't know what you mean...`，继续游戏 |

各子类的提示文本、输出顺序与原实现完全一致。

**（3）`CommandWords`：`String[]` 词表 → `Map<String, Command>` 映射**

```java
public CommandWords()
{
    commands = new LinkedHashMap<>();
    commands.put("go", new GoCommand());
    commands.put("quit", new QuitCommand());
    commands.put("help", new HelpCommand(this));
}
```

`showAll()` 直接遍历键集，`get(word)` 按命令词取命令对象（未注册或为 `null` 时返回 `null`）。原 `isCommand()` 不再需要。

**（4）`Parser`：构造数据对象 → 查表取命令**

```java
Command command = commands.get(word1);
if (command == null) {
    return new UnknownCommand();
}
command.setSecondWord(word2);
return command;
```

**（5）`Game`：删除分派逻辑**

主循环由

```java
Command command = parser.getCommand();
finished = processCommand(command);
```

改为

```java
Command command = parser.getCommand();
finished = command.execute(this);
```

`processCommand()`、`printHelp()`、`goRoom()`、`quit()` 四个方法全部删除，只保留新增的 `getCurrentRoom()` / `setCurrentRoom(Room)` 供命令对象访问房间。`Game.java` 由 174 行缩减到 112 行。

**（6）行为等价性验证**

用同一组输入（`help`、`go`、`go north`、`go east`、`go west`、`quit now`、`xyz`、`dance now`、`quit`）在重构前后各运行一次，标准输出逐字节一致。

**（7）新增一条命令的步骤**

1. 新建子类继承 `Command`，实现 `execute(Game game)`；
2. 在 `CommandWords` 的构造器中注册一行 `commands.put("xxx", new XxxCommand())`。

`Game`、`Parser` 无需改动——满足开闭原则，这是本次重构最直接的收益（后续功能扩充中新增的 `look`、`take`、`drop`、`items`、`back` 等命令均按此步骤接入）。

### 2.5 测试

在 `test/cn/edu/whut/sept/zuul/` 下新增 8 个测试类、30 个用例，覆盖命令基类、四个命令子类、命令词表、解析器与整局主循环：

| 测试类 | 用例数 | 覆盖内容 |
|---|---|---|
| `CommandTest` | 3 | 第二个词默认值、存取、清空 |
| `GoCommandTest` | 5 | 缺方向、无出口、移动成功、连续移动、重置后不残留旧方向 |
| `HelpCommandTest` | 1 | 帮助信息与命令词列表的完整输出 |
| `QuitCommandTest` | 3 | 无参数退出、带参数不退出、重置后可再次退出 |
| `UnknownCommandTest` | 2 | 未知命令提示，第二个词不影响行为 |
| `CommandWordsTest` | 4 | 已注册词返回对应子类、未注册词与 `null` 返回 `null`、`showAll` 顺序 |
| `ParserTest` | 7 | 各类输入返回的命令类型、第二个词不跨命令残留、多余词忽略 |
| `GameTest` | 5 | 脚本化输入驱动整局：移动退出、未知命令不中断、`quit now` 不退出、`help` 输出、移动失败原地不动 |

运行 `mvn test`，30 个用例全部通过（`Tests run: 30, Failures: 0, Errors: 0, Skipped: 0`）。

对应提交：`db4de19`（增加房间存取方法）→ `9b0f0f4`（命令类层次结构重构）→ `6c70beb`、`1040244`（单元测试）。
