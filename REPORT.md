# 软件工程实践1 报告

> 姓名：　　　学号：1024002524　班级：软件 2402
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
