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

## 三、功能扩充

在第二章命令类层次结构的基础上，按 README 任务 4 的候选清单完成 4 项功能扩充：

| 序号 | 功能 | 对应候选清单 | 新增/修改类 | 新增命令 |
|---|---|---|---|---|
| 1 | 房间可存放任意数量物品，查看物品信息 | 候选 1 | `Item`、`Room` | `look` |
| 2 | 独立 `Player` 类、背包与负重上限 | 候选 5 | `Player`、`Game` | `take`、`drop`、`items` |
| 3 | 逐层回退的 `back` 命令 | 候选 3 | `Game`（历史栈） | `back` |
| 4 | 魔法饼干与 `eat` 命令 | 候选 5 | `Edible`、`MagicCookie` | `eat` |

### 3.1 功能一：物品系统与 `look` 命令

**设计**

- `Item`：不可变的三属性对象——名称 `name`、描述 `description`、重量 `weight`（千克）。构造时校验名称非空、重量非负；`toString()` 输出 `cookie(1kg)` 形式，供清单展示。
- `Room`：新增 `items` 列表（`ArrayList<Item>`），提供 `addItem` / `findItem(name)` / `removeItem(name)` / `getItems()` / `getTotalWeight()`。`getItems()` 返回 `Collections.unmodifiableList` 只读视图，防止外部绕过 `Room` 直接改动物品。`getLongDescription()` 在房间有物品时追加一行 `Items: ...`，空房间的输出与原版完全一致。
- `LookCommand`：输出当前房间的完整描述；不接受第二个词（`Look what?`）。
- `Game.createRooms()` 放置 6 件物品：室外雨伞 2kg、教室笔记 1kg、酒吧啤酒 1kg、机房键盘 3kg + 显示器 8kg、办公室教材 4kg。

**运行效果**

```text
> look
You are in a lecture theater.
Exits: west
Items: notes(1kg)
```

### 3.2 功能二：`Player`、`take` / `drop` / `items` 与负重上限

**设计**

- `Player`：保存姓名、当前所在房间、背包（`List<Item>`）与负重上限（`DEFAULT_MAX_WEIGHT = 10` kg）。核心规则集中在 `canCarry(item)`：`getCarriedWeight() + item.getWeight() <= maxWeight`，恰好等于上限也允许。
- `Game` 由直接持有 `currentRoom` 改为持有 `Player`：`getCurrentRoom()` / `setCurrentRoom()` 委托给玩家，新增 `getPlayer()` 供命令访问背包状态。这样「玩家在哪、带了什么」统一归 `Player` 管理。
- `take`：第二个词为物品名。依次检查：未给名称（`Take what?`）→ 当前房间没有该物品（`There is no X here.`）→ 超重（`You cannot carry any more: X weighs Nkg, and you are already carrying a/bkg.`）→ 成功则从房间移除、放入背包（`You pick up the X.`）。
- `drop`：把背包中的物品放回当前房间；未携带时提示 `You are not carrying X.`。
- `items`：先列当前房间物品（`名称(重量) - 描述`）与 `Total weight here: Nkg`，再列背包内容与 `Total: 当前负重/上限kg`。

**运行效果**

```text
> take umbrella
You pick up the umbrella(2kg).
> items
Items in this room: (none)
Total weight here: 0kg
You are carrying:
  umbrella(2kg) - a black umbrella someone left behind
Total: 2/10kg
```

### 3.3 功能三：`back` 命令（逐层回退）

- 候选 2 的简单做法只记录「上一个房间」一个变量，回退一次后信息就丢了；这里按候选 3 用栈保存完整路径。
- `Game` 新增 `Deque<Room> history`（`ArrayDeque`）与 `moveTo(Room)` / `goBack()`：`moveTo` 在移动前把原房间 `push` 入栈；`goBack` 在栈空（已在起点）时返回 `null`，否则 `pop` 并回到该房间。`setCurrentRoom` 保留为「不记历史」的直设接口。
- `GoCommand` 的移动改走 `game.moveTo(nextRoom)`，因此只有真正的 `go` 移动才会留下历史。
- `BackCommand`：连续使用可逐层回退直至起点；已在起点时提示 `You are already at the start; there is nowhere to go back to.`；带第二个词提示 `Back takes no argument.`。

**运行效果**

```text
> go south
You are in a computing lab.
...
> go east
You are in the computing admin office.
...
> back
You retrace your steps.
You are in a computing lab.
...
> back
You retrace your steps.
You are outside the main entrance of the university.
...
> back
You are already at the start; there is nowhere to go back to.
```

### 3.4 功能四：魔法饼干与 `eat` 命令

- `Edible` 接口约定两件事：`getWeightBonus()`（吃掉后增加的负重上限）与 `getEatMessage()`（提示语）。命令层只依赖接口，不依赖具体食物类型。
- `MagicCookie extends Item implements Edible`：名 `cookie`、重 1kg、吃掉后上限 +5kg，放在办公室（`office.addItem(new MagicCookie())`）。
- `EatCommand`：先查背包，再查当前房间地面——**地上的食物可以直接吃**。若只允许吃背包里的东西，会出现死结：负重已满（10/10）→ 拿不起饼干 → 吃不到 → 上限永远提不上去。允许直接吃地面物品后，玩家满载也能吃掉饼干把上限提到 15kg。
- 非 `Edible` 物品提示 `X is not edible.`；找不到提示 `You cannot find any X here.`；成功后输出提示语与 `Your carrying capacity is now 15kg.`。

**运行效果（负重 10/10 时吃地上的饼干）**

```text
> eat cookie
You eat the magic cookie. A warm feeling spreads through you.
Your carrying capacity is now 15kg.
```

### 3.5 扩充后的命令与类图

最终共 9 条命令：`go`、`back`、`look`、`take`、`drop`、`items`、`eat`、`help`、`quit`。

```mermaid
classDiagram
    class Command {
        <<abstract>>
        +execute(Game game)* boolean
    }
    Command <|-- GoCommand
    Command <|-- BackCommand
    Command <|-- LookCommand
    Command <|-- TakeCommand
    Command <|-- DropCommand
    Command <|-- ItemsCommand
    Command <|-- EatCommand
    Command <|-- HelpCommand
    Command <|-- QuitCommand
    Command <|-- UnknownCommand

    class Room {
        -List~Item~ items
        +addItem(Item item)
        +findItem(String name) Item
        +removeItem(String name) Item
        +getItems() List~Item~
        +getTotalWeight() int
    }
    class Item {
        -String name
        -String description
        -int weight
    }
    class Edible {
        <<interface>>
        +getWeightBonus() int
        +getEatMessage() String
    }
    class MagicCookie {
        +BONUS_WEIGHT int$
        +getWeightBonus() int
        +getEatMessage() String
    }
    class Player {
        -Room currentRoom
        -List~Item~ inventory
        -int maxWeight
        +canCarry(Item item) boolean
        +take(Item item) boolean
        +drop(String name) Item
        +describeInventory() String
    }
    class Game {
        -Parser parser
        -Player player
        -Deque~Room~ history
        +moveTo(Room room)
        +goBack() Room
        +getPlayer() Player
    }

    Edible <|.. MagicCookie : 实现
    Item <|-- MagicCookie : 继承
    Room o-- Item : 地面物品
    Player o-- Item : 背包物品
    Player --> Room : 所在房间
    Game *-- Player : 持有
    Game --> Room : 历史栈/当前房间
    CommandWords o-- Command : 注册
    Command ..> Game : execute 参数
```

### 3.6 新增命令的成本

加入 `back`、`eat` 时只需两步：新建子类（各约 40~70 行，含注释），并在 `CommandWords` 构造器中加一行 `commands.put("back", new BackCommand())`。`Parser`、`Command` 自第二章重构后未再修改，`Game` 只在提供新状态（物品、玩家、历史栈）时改动，验证了第二章「新增命令无需修改主控分派逻辑」的重构收益。

## 四、单元测试

### 4.1 测试策略

- 使用 JUnit 5（`junit-jupiter` 5.11.4）与 Maven Surefire 3.5.2，测试源码位于 `test/`（与 `src/` 同包 `cn.edu.whut.sept.zuul`），`mvn test` 一键运行。
- 命令类测试统一用 `System.setOut` 重定向到 `ByteArrayOutputStream`，捕获并断言终端输出；`Parser` 与整局流程测试另外用 `System.setIn` 喂入脚本化输入，测后恢复标准流。
- 输出断言前把 `\r\n` 统一为 `\n`，避免 Windows 换行符造成误报。
- 状态类测试（`Item`、`Room`、`Player`、`Game` 的历史栈）直接断言对象状态：物品归属、负重数值、当前房间、背包内容。
- 边界与异常：负重恰好等于上限允许、超过上限拒绝且状态不变；名称为空/重量为负抛 `IllegalArgumentException`；`getItems()` / `getInventory()` 只读视图抛 `UnsupportedOperationException`；解析器「第二个词」不跨命令残留；`back` 在起点与走到深层后的行为。

### 4.2 测试清单

18 个测试类、95 个用例：

| 测试类 | 用例数 | 覆盖内容 |
|---|---|---|
| `ItemTest` | 5 | 属性读取、空名称/负重量校验、零重量合法、展示格式 |
| `RoomTest` | 10 | 物品增删查、总重、只读视图、长描述格式（空/非空）、出口查询 |
| `PlayerTest` | 11 | 初始状态、拾取/丢弃、恰好满负重、超重拒绝、提升上限、只读背包、描述文本 |
| `MagicCookieTest` | 3 | 物品属性、`Edible` 约定与增量值、进食提示 |
| `CommandTest` | 3 | `Command` 基类第二个词存取与清空 |
| `GoCommandTest` | 5 | 缺方向、无出口、移动成功、连续移动、重置残留 |
| `LookCommandTest` | 4 | 房间描述、物品清单、拒绝多余词、移动后查看新房间 |
| `TakeCommandTest` | 6 | 缺参数、物品不存在、成功转移、超重拒绝、恰好上限、跨房间不可拾取 |
| `DropCommandTest` | 4 | 缺参数、未携带、放回当前房间、在另一房间丢弃 |
| `ItemsCommandTest` | 4 | 房间+空背包、取走后的空房间、多物品与总重、拒绝多余词 |
| `BackCommandTest` | 4 | 起点边界、单步回退、多步逐层回退、拒绝多余词 |
| `EatCommandTest` | 6 | 缺参数、找不到、非食物、吃背包里的饼干、吃地上饼干、负重满时吃地面饼干 |
| `HelpCommandTest` | 1 | 帮助信息与命令词列表完整输出 |
| `QuitCommandTest` | 3 | 退出判定、带参数提示、重置后再退出 |
| `UnknownCommandTest` | 2 | 未知命令提示、第二个词不影响行为 |
| `CommandWordsTest` | 4 | 已注册词映射到对应子类、未注册/null 返回 null、`showAll` 顺序 |
| `ParserTest` | 7 | 各类输入的解析结果、未知词与空行、第二个词不残留、多余词忽略 |
| `GameTest` | 13 | 整局主循环集成测试（见 4.3） |

### 4.3 集成测试与断言维护

`GameTest` 用脚本化输入驱动整局 `Game.play()`，覆盖：移动后退出、未知命令不中断、`quit now` 不退出、`help` 输出、移动失败原地不动、`look` 查看物品、玩家初始与当前房间一致、`take → items → go → drop → look` 全流程、历史栈单步/多步回退、`setCurrentRoom` 不记历史、整局 `back` 回退到起点、到办公室吃饼干提升上限并反映在 `items` 输出中。

开发过程中「改代码后旧测试变红」的情况都定位了原因并同步更新断言：

1. 地图放置物品后，`LookCommandTest` 中「房间无物品」的旧断言不再成立 → 改为断言新的 `Items: umbrella(2kg)` 输出，并用追加物品验证清单顺序；
2. 增加 `look` / `take` / `drop` / `items` / `back` / `eat` 命令后，`CommandWordsTest` / `HelpCommandTest` / `GameTest` 中 `help` 命令词顺序的断言随注册顺序同步更新。

### 4.4 运行结果

`mvn test`：

```text
Tests run: 95, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

`javadoc` 生成全部类的 API 文档，零警告。对应提交：`6c70beb`、`1040244`（命令重构阶段的测试）以及各功能提交中随功能一起加入的测试。

## 五、开发过程与版本管理

### 5.1 仓库与分支模型

- 仓库：`https://github.com/L123121/world-of-zuul-1-template`（由模板仓库 `wutaise/world-of-zuul-1-template` Fork 而来）。
- 分支：
  - `master`：默认分支，只通过 Pull Request 合入，保持可运行、可展示最终成果；
  - `develop`：日常开发分支，所有提交先进入 `develop`，一个任务或一组功能完成后再通过 PR 合入 `master`。
- 两次 Pull Request：
  - [PR #1](https://github.com/L123121/world-of-zuul-1-template/pull/1)：任务 1~3（Maven 构建、结构分析与 UML、javadoc 标注、命令分派重构与单元测试），已合并（merge commit `4581da3`）；
  - [PR #2](https://github.com/L123121/world-of-zuul-1-template/pull/2)：4 项功能扩充、单元测试与 `REPORT.md` 第三~五章（`develop` → `master`）。

### 5.2 提交规范

采用 Conventional Commits 前缀 + 中文摘要 + 要点式正文：

| 前缀 | 用途 |
|---|---|
| `chore` | 构建配置 |
| `docs` | 报告与注释文档 |
| `refactor` | 不改变行为的重构 |
| `test` | 单元测试 |
| `feat` | 新功能 |

每个提交只做一件事，均能编译通过、测试全绿；正文列出关键类/方法与验证结果，便于回溯。

### 5.3 提交记录（23 个开发提交，按时间顺序）

| 阶段 | 日期 | 提交 | 说明 |
|---|---|---|---|
| 构建与任务 1 | 12-05 | `2596389` `1aa536d` | Maven/JUnit 配置；REPORT 第一章结构分析 |
| 任务 2 | 12-05 | `c5a819e` | javadoc 全量标注（零警告） |
| 任务 3 | 12-15 | `db4de19` `9b0f0f4` | 房间存取方法；命令类层次结构重构 |
| 任务 3 测试与报告 | 12-15 | `6c70beb` `1040244` `57f2435` | 30 个用例；REPORT 第二章 |
| 功能一（物品 + look） | 12-15 | `c3d04c5` `748aedb` `621f7c9` `3c1c4ce` | Item → Room 物品容器 → LookCommand → 地图放物品 |
| 功能二（Player + take/drop/items） | 12-15 | `2994967` `540ca79` `5f3e589` `9c9ea2c` `df2ca4c` | Player → Game 接入 → take → drop → items |
| 功能三（back） | 12-17 | `9b3a156` `054c728` | 历史栈 moveTo/goBack；BackCommand |
| 功能四（魔法饼干 + eat） | 12-17 | `4005766` `74d7db4` | Edible/MagicCookie；EatCommand |
| 报告 | 12-17 | `0b9cdd6` `31a277b` | REPORT 第三、四章 |

> 第五章本节内容作为单独的 `docs` 提交补充，未计入上表。

### 5.4 质量检查

- 每次提交前运行 `mvn test` 确认全部用例通过（定稿时 95 个）；
- 涉及源码注释变动时运行 `javadoc` 确认零警告；
- 重构提交（`9b0f0f4`）前后用同一组输入运行游戏并 `diff` 标准输出，确认行为逐字节一致；
- 大规模改动后在命令行手动试玩关键流程（物品拾取/丢弃、超重提示、吃饼干、回退到起点）。

### 5.5 开发过程中的问题记录

- **命令对象复用导致的状态残留**：`CommandWords` 中每个命令词只创建一个命令对象，`secondWord` 在多条命令间共享。解析器对每次输入都调用 `setSecondWord(word2)`（未提供时写入 `null`），并在 `ParserTest` 中用 `go east` 后接 `go` 的输入序列专门断言第二个词不残留。
- **地图放物品后旧断言失效**：`LookCommandTest` 原先断言「房间输出不含 Items」，放入初始物品后失败；确认是测试数据变化而非回归，更新断言并新增「追加物品后清单顺序」用例。
- **吃饼干的死结**：设计 `eat` 时在预演实现中发现「只能吃背包物品 → 负重满拿不起饼干 → 永远吃不到」，改为先查背包、再查地面，并补充 `EatCommandTest.eatCookieFromGroundWhileOverloaded` 固定该场景。
- **javadoc 隐式构造器警告**：新公共类未写构造器时 javadoc 报「使用不提供注释的默认构造器」，为各命令子类补上带注释的显式构造器后恢复零警告。

### 5.6 过程反思

- 先完成命令类层次结构重构（任务 3），后续 6 个新命令全部按「新建子类 + 注册一行」接入，没有再改动 `Parser` 与 `Command`，重构收益在功能扩充阶段得到验证。
- 提交粒度按「一个类 / 一个命令一次提交」控制，测试与功能一起提交，保证每个提交都可独立回滚、可单独验证。
- 仓库的 GitHub Actions 沿用 fork 默认设置未启用，本地以 `mvn test` 与 `javadoc` 作为每次提交的门槛；模板自带的 `linter.yml` 工作流文件保持原样未改动。
