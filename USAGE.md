# MultiBlocky — 使用指南

MultiBlocky 是一个自定义多方块机器框架，支持通过 **JSON 文件**或 **CraftTweaker 脚本**定义结构、界面和配方。下面按照"你实际会遇到的顺序"来讲。

---

## 目录

1. [方块一览](#方块一览)
2. [JSON 定义机器](#json-定义机器)
   - [文件位置](#文件位置)
   - [结构字段](#结构字段)
   - [pattern 特殊字符](#pattern-特殊字符)
   - [GUI 字段](#gui-字段)
   - [内置配方](#内置配方)
3. [CraftTweaker 脚本](#crafttweaker-脚本)
   - [定义机器结构](#定义机器结构)
   - [添加配方](#添加配方)
   - [移除配方](#移除配方)
4. [发电机配方](#发电机配方)
5. [IO 方块的固定界面](#io-方块的固定界面)
6. [完整示例：3×3×3 煤炭发电机](#完整示例3×3×3-煤炭发电机)
7. [完整示例：熔炼机](#完整示例熔炼机)
8. [FAQ](#faq)

---

## 方块一览

| 方块 | 用途 | 右键 |
|------|------|------|
| `machine_controller` | 多方块结构控制器，右键打开机器 GUI | ✅ 打开机器界面 |
| `machine_casing` | 结构外壳，pattern 里用自定义字符 | — |
| `item_input` | 物品输入口（5 个等级） | ✅ 打开物品槽界面 |
| `item_output` | 物品输出口（5 个等级） | ✅ 打开物品槽界面 |
| `fluid_input` | 流体输入口（5 个等级） | ✅ 打开流体罐界面 |
| `fluid_output` | 流体输出口（5 个等级） | ✅ 打开流体罐界面 |
| `energy_input` | 能量输入口，从外部接收 RF(5 个等级) | ✅ 打开能量条界面 |
| `energy_output` | 能量输出口,向外输出 RF(5 个等级) | ✅ 打开能量条界面 |
| `blue_print` | 蓝图物品,用于绑定机器类型 | ✅ 右键控制器记录机器 |
| `binding_stick` | 绑定棒,用于激活多方块结构 | ✅ 右键控制器完成绑定 |

> 所有 IO 方块都有 basic / advanced / super / ultra / ultimate 五个等级，meta 值 0~4 对应。

---

## 蓝图绑定系统

MultiBlocky 提供了一套蓝图绑定机制，让玩家可以“记录”机器类型并激活结构：

### 使用流程

1. **绑定蓝图** — 手持空白蓝图，右键点击已经放置好的机器控制器，蓝图会记录该机器类型
2. **复制到绑定棒** — 手持已绑定的蓝图，右键点击绑定棒，将机器信息复制到棒上
3. **激活结构** — 手持绑定棒，右键点击另一个同类型机器的控制器，消耗催化剂完成绑定

### 催化剂系统

每台机器可以在 JSON 定义中指定催化剂（`catalyst` 字段），绑定时会消耗该物品：

```json
"catalyst": { "item": "minecraft:diamond", "count": 1 }
```

> 蓝图的 tooltip 会显示该机器需要的催化剂类型和数量。

---

## JSON 定义机器

### 文件位置

首次启动后，`config/multiblocky/machines/` 目录会自动创建，里面有两个示例文件。把你自己的 `.json` 文件丢进去就行，重启游戏生效。

```
config/
└── multiblocky/
    └── machines/
        ├── example_generator.json   ← 自动生成的示例
        ├── example_crafter.json
        └── my_machine.json          ← 你自己的
```

---

### 结构字段

```json
{
  "id":   "my_machine",
  "name": "My Machine",

  "size": { "width": 3, "height": 3, "depth": 3 },

  "blocks": {
    "A": { "block": "multiblocky:machine_casing" },
    "B": { "block": "minecraft:iron_block" },
    "X": { "block": "minecraft:furnace", "meta": 3 }
  },

  "pattern": [
    ["AAA", "ACA", "AAA"],
    ["AAA", "A A", "AAA"],
    ["AIA", "AOA", "AEA"]
  ],

  "gui": { ... },

  "recipes": [ ... ]
}
```

- `id` — 唯一标识符，CraftTweaker 里也用这个来引用
- `size` — width（X轴）/ height（Y轴）/ depth（Z轴），单位方块
- `blocks` — 字符到方块的映射，`meta` 可省略（默认 0）
- `pattern` — 数组按 **Y 从下到上**排列，每层是一个字符串数组（Z 轴方向）

---

### pattern 特殊字符

这些字符不需要在 `blocks` 里声明，直接用就好：

| 字符 | 对应方块 | 说明 |
|------|----------|------|
| `C` | 控制器自身 | **必须有且只有一个** |
| ` `（空格） | 任意方块 | 不检查，留空位 |
| `I` | `multiblocky:item_input` | 物品输入口 |
| `O` | `multiblocky:item_output` | 物品输出口 |
| `i` | `multiblocky:fluid_input` | 流体输入口 |
| `o` | `multiblocky:fluid_output` | 流体输出口 |
| `E` | `multiblocky:energy_input` | 能量输入口 |
| `G` | `multiblocky:energy_output` | 能量输出口 |

> `energy_output` 忽略 meta 检查，所以各等级的 G 都能匹配。

---

### GUI 字段

`gui` 段控制右键控制器时打开的界面，省略的话会用默认布局（能量条 + 进度条 + 状态图标）。

```json
"gui": {
  "width":   176,
  "height":  166,
  "texture": "multiblocky:textures/gui/machine_controller.png",
  "elements": [
    { "type": "energy_bar",       "x": 8,   "y": 16, "width": 16, "height": 54 },
    { "type": "progress_bar",     "x": 79,  "y": 34, "width": 24, "height": 17 },
    { "type": "status_icon",      "x": 8,   "y": 75, "width": 16, "height": 16 },
    { "type": "item_slot",        "x": 44,  "y": 20, "width": 18, "height": 18, "input": true  },
    { "type": "item_slot",        "x": 116, "y": 20, "width": 18, "height": 18, "input": false },
    { "type": "fluid_tank",       "x": 152, "y": 16, "width": 16, "height": 54 },
    { "type": "player_inventory", "x": 8,   "y": 84, "width": 162, "height": 76 }
  ]
}
```

支持的元素类型：

| type | 说明 | 特殊字段 |
|------|------|----------|
| `energy_bar` | 能量条，从下往上填充 | — |
| `progress_bar` | 进度条，从左往右填充 | — |
| `status_icon` | 结构是否形成的状态图标 | — |
| `fluid_tank` | 流体柱显示 | — |
| `item_slot` | 物品格 | `"input": true/false`（输入/输出槽） |
| `player_inventory` | 玩家背包，固定渲染 | — |
| `text_static` | 静态文本（标题等） | `"text"`、`"textColor"`（支持 l10n key） |
| `text_dynamic` | 动态文本（能量、流体等信息） | `"text"`（支持占位符和 l10n key） |
| `text_progress` | 进度百分比文本 | `"text"`（支持 `{progress}` 占位符） |
| `button` | 启动/停止按钮 | `"textStart"`、`"textStop"`（l10n key） |

---

### GUI 文本本地化

所有玩家可见的 GUI 文本都支持多语言本地化。系统会自动识别以 `gui.text.` 开头的文本作为本地化 key：

**静态文本本地化：**

```json
{ "type": "text_static", "x": 60, "y": 6, "text": "gui.text.generator", "textColor": "#404040" }
```

这会在英文客户端显示 "Generator"，中文客户端显示 "发电机"。

**动态文本本地化：**

```json
{ "type": "text_dynamic", "x": 30, "y": 20, "text": "{energy}/{maxEnergy} gui.text.energy_unit", "textColor": "#00AA00" }
```

这会显示类似 "5000/100000 RF" 的效果，其中 "RF" 会根据语言自动切换（如果有对应翻译）。

**常用本地化 key：**

| Key | 英文 | 中文 |
|-----|------|------|
| `gui.text.generator` | Generator | 发电机 |
| `gui.text.energy_unit` | RF | RF |
| `gui.button.start` | Start | 启动 |
| `gui.button.stop` | Stop | 停止 |
| `gui.tooltip.energy.generating` | Generating: %d RF/t | 发电中：%d RF/t |
| `gui.tooltip.energy.stored` | %d / %d RF | %d / %d RF |
| `gui.tooltip.progress` | Progress: %d%% | 进度：%d%% |
| `gui.tooltip.structure.formed` | Structure: Formed | 结构：已完成 |
| `gui.tooltip.structure.incomplete` | Structure: Incomplete | 结构：未完成 |

> 如果你想添加自定义本地化文本，可以在模组资源包的 `lang/en_US.lang` 和 `lang/zh_CN.lang` 中添加对应的 key-value 对。

---

### 内置配方

直接写在 JSON 的 `recipes` 数组里，随机器定义一起加载：

```json
"recipes": [
  {
    "id":             "smelt_iron",
    "duration":       200,
    "energy_per_tick": 100,
    "energy_output":   0,
    "item_inputs":  [ { "item": "minecraft:iron_ore", "count": 1 } ],
    "item_outputs": [ { "item": "minecraft:iron_ingot", "count": 2 } ],
    "fluid_inputs":  [],
    "fluid_outputs": []
  }
]
```

| 字段 | 说明 |
|------|------|
| `duration` | 配方总 tick 数（20 tick = 1 秒） |
| `energy_per_tick` | 每 tick 消耗 RF（耗能机器用） |
| `energy_output` | 每 tick 产出 RF（发电机用，与上面互斥） |
| `item_inputs/outputs` | 物品列表，每项：`item`（modid:name）、`meta`（可省略）、`count` |
| `fluid_inputs/outputs` | 流体列表，每项：`fluid`（流体名）、`amount`（mB） |

---

## CraftTweaker 脚本

需要安装 CraftTweaker / MineTweaker3，在 `.zs` 脚本里先导入：

```zenscript
import mods.multiblocky.Machine;
import mods.multiblocky.Recipe;
```

---

### 定义机器结构

完全不用 JSON，直接在脚本里定义一台机器：

```zenscript
Machine.define(
    "ct_furnace",                  // machineId（唯一）
    "CT Furnace",                  // 显示名
    3, 3, 3,                       // width, height, depth
    [                              // pattern 行，按 Y 从下到上、Z 从前到后
        "AAA", "ACA", "AAA",       // Y=0 层（底层）
        "AEA", "A A", "AGA",       // Y=1 层（中层）
        "AIA", "A A", "AOA"        // Y=2 层（顶层）
    ],
    {                              // blocks 映射
        "A": "multiblocky:machine_casing",
        "B": "minecraft:iron_block"
    }
);
```

> `blocks` 映射的值格式是 `"modid:block"` 或 `"modid:block:meta"`。特殊字符（`C/I/O/i/o/E/G`）不需要在这里声明。

---

### 添加配方

```zenscript
// 普通耗能配方
Recipe.add(
    "ct_furnace",              // machineId
    "iron_from_ore",           // recipeId（唯一）
    200,                       // duration（tick）
    100,                       // energy_per_tick（RF/t，耗能）
    0,                         // energy_output（RF/t，产能，耗能机器填 0）
    [<minecraft:iron_ore>],    // 物品输入
    [<minecraft:iron_ingot> * 2], // 物品输出
    null,                      // 流体输入（不需要就填 null）
    null                       // 流体输出
);

// 带流体的配方
Recipe.add(
    "my_electrolyzer",
    "water_to_hydrogen",
    400, 200, 0,
    null,
    null,
    [<liquid:water> * 1000],
    [<liquid:hydrogen> * 2000]
);
```

---

### 移除配方

```zenscript
Recipe.remove("ct_furnace", "iron_from_ore");
```

> 目前移除操作不支持撤销（reload 后重新触发脚本即可恢复）。

---

## 发电机配方

把 `energy_per_tick` 设为 `0`，`energy_output` 设为正数，这条配方就变成发电机配方——消耗输入物品/流体，往外输出能量。

**JSON 写法：**

```json
{
  "id":              "coal_gen",
  "duration":        1600,
  "energy_per_tick": 0,
  "energy_output":   80,
  "item_inputs":     [ { "item": "minecraft:coal", "count": 1 } ],
  "item_outputs":    [],
  "fluid_inputs":    [],
  "fluid_outputs":   []
}
```

**CraftTweaker 写法：**

```zenscript
Recipe.add("my_generator", "coal_gen",
    1600, 0, 80,               // duration=1600t, 不消耗能量, 产出 80 RF/t
    [<minecraft:coal>], null, null, null
);
```

发电机会把产出的能量推给**相邻的任意能量接收方块**（包括其他模组的机器），也可以配合 `energy_output` 方块先存起来再传输。

---

## IO 方块的固定界面

这些方块右键就能打开，不需要机器已经成型：

**物品输入 / 物品输出**
- 界面里显示该方块自己的物品槽（1~9 个，取决于等级）
- 物品输入槽可以手动放入；物品输出槽只读，只能拿出

**流体输入 / 流体输出**
- 中间是一个流体柱，鼠标悬停显示流体名称和当前容量
- 可以用桶、管道等向里灌/抽流体

**能量输入 / 能量输出**
- 中间是能量条（RF），悬停显示 `当前 / 最大 RF`
- 能量通过相邻管线自动传输，界面只是查看用

---

## 完整示例：3×3×3 煤炭发电机

`config/multiblocky/machines/coal_generator.json`

```json
{
  "id":   "coal_generator",
  "name": "Coal Generator",
  "size": { "width": 3, "height": 3, "depth": 3 },
  "blocks": {
    "A": { "block": "multiblocky:machine_casing" }
  },
  "pattern": [
    ["AAA", "ACA", "AAA"],
    ["AAA", "AIA", "AAA"],
    ["AGA", "AGA", "AGA"]
  ],
  "gui": {
    "width": 176, "height": 166,
    "texture": "multiblocky:textures/gui/machine_controller.png",
    "elements": [
      { "type": "energy_bar",       "x": 8,   "y": 16, "width": 16, "height": 54 },
      { "type": "progress_bar",     "x": 79,  "y": 34, "width": 24, "height": 17 },
      { "type": "status_icon",      "x": 8,   "y": 75, "width": 16, "height": 16 },
      { "type": "player_inventory", "x": 8,   "y": 84, "width": 162, "height": 76 }
    ]
  },
  "recipes": [
    {
      "id": "coal",
      "duration": 1600,
      "energy_per_tick": 0,
      "energy_output": 80,
      "item_inputs":  [ { "item": "minecraft:coal", "meta": 0, "count": 1 } ],
      "item_outputs": [],
      "fluid_inputs":  [],
      "fluid_outputs": []
    },
    {
      "id": "charcoal",
      "duration": 1600,
      "energy_per_tick": 0,
      "energy_output": 80,
      "item_inputs":  [ { "item": "minecraft:coal", "meta": 1, "count": 1 } ],
      "item_outputs": [],
      "fluid_inputs":  [],
      "fluid_outputs": []
    }
  ]
}
```

结构示意（Y=0 底层，C 是控制器，I 是物品输入口，G 是能量输出口）：

```
Y=0  A A A      Y=1  A A A      Y=2  A G A
     A C A           A I A           A G A
     A A A           A A A           A G A
```

---

## 完整示例：熔炼机

这台机器用 CraftTweaker 定义结构，配方也全走脚本：

`scripts/smelter.zs`

```zenscript
import mods.multiblocky.Machine;
import mods.multiblocky.Recipe;

// 定义结构
Machine.define(
    "advanced_smelter", "Advanced Smelter",
    3, 3, 3,
    [
        "AAA", "ACA", "AAA",
        "AEA", "A A", "AOA",
        "AIA", "A A", "AAA"
    ],
    { "A": "multiblocky:machine_casing" }
);

// 铁矿 → 铁锭 x2
Recipe.add("advanced_smelter", "iron",
    200, 100, 0,
    [<minecraft:iron_ore>],
    [<minecraft:iron_ingot> * 2],
    null, null
);

// 金矿 → 金锭 x2
Recipe.add("advanced_smelter", "gold",
    200, 100, 0,
    [<minecraft:gold_ore>],
    [<minecraft:gold_ingot> * 2],
    null, null
);

// 钻石矿 → 钻石 x2（贵一点，费能量）
Recipe.add("advanced_smelter", "diamond",
    400, 500, 0,
    [<minecraft:diamond_ore>],
    [<minecraft:diamond> * 2],
    null, null
);
```

---

## FAQ

**Q: 机器一直显示"结构未形成"？**
每 20 tick 检查一次结构，放好后等 1 秒。如果还不行，检查 pattern 里的字符是否和 blocks 映射对上，以及控制器的 `C` 位置是否只有一个。

**Q: 发电机转了但没有能量输出？**
能量输出口（`G`/`energy_output` 方块）需要有接收方——把它直接贴着能量导管或能量机器放。能量输出口本身也有一个缓冲，满了就停止接收。

**Q: CraftTweaker 脚本里定义的机器和 JSON 里定义的可以共存吗？**
完全可以，ID 不冲突就行。CT 脚本在每次 `/mt reload` 后重新应用，JSON 机器在重启后加载。

**Q: 一台机器能同时有多个物品输入口？**
pattern 里放多个 `I`，结构成型后控制器会自动收集所有输入口的物品来匹配配方。流体同理。

**Q: 物品输出口满了会怎样？**
配方完成时优先塞进输出口，输出口满了多余的物品会被丢弃（后续版本可能改成卡住配方）。

**Q: `meta` 不填默认是多少？**
item 和 block 的 meta 不填都默认 `0`。
