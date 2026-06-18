# 扫雷 JavaFX

经典扫雷游戏的 Java 重写版，内置 AI 求解器，支持 MySQL 数据库存储。

## 功能

### 游戏
- 三级难度：初级(9×9, 10雷)、中级(16×16, 40雷)、高级(16×30, 99雷)
- 自定义难度：9-30行/列，10-668雷
- 左键揭开、右键标记(旗子→问号→空)、和弦点击(双击数字格)
- 首次点击保护：首次点击位置及8邻居无雷
- 计时器(0-999秒)、剩余雷计数器
- 键盘快捷键：R 重新开始

### AI 求解器
- **单步推理**：执行一次逻辑推理并执行得出的行动
- **自动求解**：循环自动推理直到游戏结束
- 五级策略：单约束极值 → 子集推理 → 连通分量分解 → CSP穷举(≤20格) → 启发式概率
- 可视化提示：安全格绿色、雷格红色

### 数据库 (MySQL)
- 游戏记录：每次游戏结束自动记录(难度、用时、胜负、AI使用)
- 排行榜：按难度查看最佳成绩
- 游戏存档：游戏中途保存/加载

### 界面
- 三种主题：经典浅色、Windows XP、暗色主题
- 音效：点击、标旗、爆炸、胜利
- 动画：格子揭开缩放、标旗弹性、踩雷扩散

## 环境要求

- Java 17+
- Maven 3.6+
- MySQL 5.7+ (phpStudy 等集成环境均可)

## 快速开始

### 1. 数据库准备

确保 MySQL 正在运行，执行建表脚本：

```bash
mysql -u root -p < sql/schema.sql
```

或在代码中配置 `DBConnection.java` 的连接信息（默认 root/root, 端口 3306）。

### 2. 编译运行

```bash
cd minesweeper-java
mvn compile
mvn javafx:run
```

### 3. 打包

```bash
mvn clean package -DskipTests
# 生成 target/minesweeper-java-1.0.0.jar
```

## 项目结构

```
minesweeper-java/
├── pom.xml                          # Maven 构建配置
├── build.bat                        # Windows 打包脚本
├── sql/
│   └── schema.sql                   # 数据库建表脚本
└── src/main/java/com/minesweeper/
    ├── Main.java                    # 程序入口
    ├── core/                        # 游戏核心逻辑 (纯 Java，不依赖 UI)
    │   ├── Cell.java                # 格子实体
    │   ├── Board.java               # 棋盘 (布雷、邻居查询)
    │   ├── Game.java                # 游戏控制器 (状态机、点击处理)
    │   ├── GameState.java           # 状态枚举
    │   ├── Difficulty.java          # 难度枚举
    │   └── GameTimer.java           # 计时器
    ├── solver/                      # AI 求解器
    │   ├── Solver.java              # 五级策略求解器主类
    │   ├── Constraint.java          # 约束实体 {cells, sum}
    │   └── SolveResult.java         # 求解结果
    ├── db/                          # 数据库层
    │   ├── DBConnection.java        # MySQL 连接
    │   ├── DBInitializer.java       # 自动建表
    │   ├── PlayerDAO.java           # 玩家 CRUD
    │   ├── GameRecordDAO.java       # 游戏记录 / 排行榜
    │   ├── SaveGameDAO.java         # 存档 CRUD
    │   └── entity/                  # 实体类
    └── ui/                          # JavaFX 界面
        ├── MainController.java      # 主窗口控制器
        ├── BoardView.java           # 棋盘渲染
        ├── CellView.java            # 格子组件 (动画)
        ├── DigitDisplay.java        # 七段数码管显示
        ├── FaceButton.java          # 表情按钮
        ├── AISidebar.java           # AI 控制面板
        └── Theme.java               # 三套主题配置
```

## 技术栈

| 技术 | 用途 |
|------|------|
| Java 17 | 语言 |
| JavaFX 21 | GUI |
| MySQL 8.0 / 5.7 | 数据库 |
| MySQL Connector/J 8.0 | JDBC 驱动 |
| Gson 2.10 | JSON 序列化 (存档) |
| Maven | 构建工具 |
