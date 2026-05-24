# 蓝图与绑定系统使用说明

## 概述

本模组新增了**蓝图(Blueprint)**和**绑定棒(Binding Stick)**系统，用于管理和激活多方块机器。

## 新增物品

### 1. 蓝图 (Blueprint)

**合成配方：**
```
PPP
PDP
PPP
```
- P = 纸 (Paper)
- D = 钻石 (Diamond)

**功能：**
- 用于记录和保存特定多方块机器的信息
- 右键点击已放置的机器控制器，将机器类型绑定到蓝图中
- 绑定后会在 tooltip 中显示机器名称、ID 和所需催化剂

### 2. 绑定棒 (Binding Stick)

**合成配方：**
```
 E
S  
```
- S = 木棍 (Stick)
- E = 末影珍珠 (Ender Pearl)

**功能：**
- 用于将蓝图记录的机器信息应用到机器控制器
- 使用时会消耗指定的催化剂物品
- 完成绑定后，机器才能进行结构检测并运行

## 使用流程

### 第一步：绑定蓝图到机器

1. 放置一个机器控制器方块
2. 手持**空白蓝图**
3. 右键点击机器控制器
4. 蓝图会记录该机器的类型信息

**提示：** 绑定后，将鼠标悬停在蓝图上可查看：
- 已绑定的机器名称
- 机器 ID
- 需要的催化剂（如果有）

### 第二步：使用绑定棒激活机器

1. 确保背包中有**已绑定的蓝图**
2. 主手持**绑定棒**
3. 确保背包中有配方要求的**催化剂物品**
4. 右键点击要激活的机器控制器
5. 系统会：
   - 检查蓝图是否已绑定
   - 检查玩家是否有催化剂
   - 消耗催化剂
   - 完成机器绑定

### 第三步：机器运行

绑定完成后：
- 机器会自动检查结构完整性
- 结构完整时，机器可以启动运行
- 可以通过 GUI 控制机器的启动/停止

## 催化剂系统

### 什么是催化剂？

催化剂是多方块机器**成型时必须消耗**的特殊物品。每个机器类型可以在 JSON 配置中指定自己的催化剂。

### 配置催化剂

在机器定义的 JSON 文件中添加 `catalyst` 字段：

```json
{
  "id": "example_generator",
  "name": "Example Generator",
  "catalyst": { 
    "item": "minecraft:diamond", 
    "count": 1 
  },
  ...
}
```

**催化剂字段说明：**
- `item`: 催化剂物品 ID（格式：`modid:item_name`）
- `count`: 需要的数量（可选，默认为 1）
- `meta`: 物品耐久值（可选，默认为 0）

### 催化剂示例

**钻石催化剂：**
```json
"catalyst": { "item": "minecraft:diamond", "count": 1 }
```

**红石催化剂：**
```json
"catalyst": { "item": "minecraft:redstone", "count": 16 }
```

**特定耐久值的物品：**
```json
"catalyst": { "item": "minecraft:wool", "meta": 14, "count": 4 }
```

**无催化剂（可选）：**
如果不添加 `catalyst` 字段，机器绑定不需要消耗物品。

## 完整示例

### 示例场景：绑定煤炭发电机

1. **准备材料：**
   - 1x 蓝图
   - 1x 绑定棒
   - 1x 钻石（催化剂）
   - 已放置的机器控制器

2. **绑定蓝图：**
   ```
   手持蓝图 → 右键机器控制器
   提示："蓝图已绑定: Example Generator (example_generator)"
   ```

3. **激活机器：**
   ```
   主手持绑定棒，背包有蓝图和钻石
   右键机器控制器
   提示："成功绑定机器: Example Generator"
   钻石被消耗
   ```

4. **完成！**
   - 机器现在可以检测结构
   - 搭建完整的多方块结构后，机器会成型
   - 可以通过 GUI 启动机器

## 注意事项

1. **每个控制器只能绑定一次**
   - 已绑定的控制器无法重新绑定
   - 需要破坏并重新放置控制器才能更换机器类型

2. **催化剂只在绑定时消耗**
   - 绑定完成后，催化剂不会再次消耗
   - 机器运行不需要催化剂

3. **蓝图可重复使用**
   - 一个蓝图可以绑定多个控制器
   - 蓝图绑定信息不会被消耗

4. **结构检查**
   - 只有绑定后的机器才会进行结构检测
   - 未绑定的机器不会成型

## 技术细节

### NBT 数据存储

**蓝图 NBT：**
```
- BoundMachine: 机器 ID（字符串）
- MachineName: 机器名称（字符串）
```

**控制器 NBT：**
```
- MachineId: 机器 ID（字符串）
- IsBound: 是否已绑定（布尔值）
- IsFormed: 结构是否完整（布尔值）
- IsRunning: 是否运行中（布尔值）
```

### API 使用

**蓝图工具方法：**
```java
// 获取绑定的机器 ID
String machineId = ItemBlueprint.getBoundMachineId(blueprintStack);

// 检查是否已绑定
boolean isBound = ItemBlueprint.isBound(blueprintStack);

// 清除绑定
ItemBlueprint.clearBinding(blueprintStack);
```

**机器定义方法：**
```java
// 检查是否有催化剂
boolean hasCatalyst = machineDefinition.hasCatalyst();

// 获取催化剂物品
ItemStack catalyst = machineDefinition.getCatalyst();
```

## 故障排除

### 问题：绑定棒无法使用

**可能原因：**
1. 背包中没有已绑定的蓝图
2. 蓝图未绑定任何机器
3. 目标控制器已经绑定
4. 缺少催化剂物品

**解决方法：**
- 确保蓝图已正确绑定（查看 tooltip）
- 检查背包中是否有催化剂
- 确认控制器未绑定过

### 问题：机器无法成型

**可能原因：**
1. 机器未绑定
2. 结构搭建不正确
3. 方块类型或位置错误

**解决方法：**
- 使用绑定棒完成绑定
- 检查机器 JSON 中的 pattern 定义
- 确认所有方块类型和位置正确

## CraftTweaker 集成

可以通过 CraftTweaker 脚本添加带催化剂的机器：

```zenscript
# 添加带催化剂的机器
val generator = new MachineDefinition(
    "custom_generator",
    "Custom Generator",
    structure,
    guiConfig,
    recipes,
    <minecraft:diamond> * 2  # 催化剂：2个钻石
);

MachineDefinitionRegistry.register(generator);
```

---

**版本：** 1.0.0  
**Minecraft 版本：** 1.7.10  
**Forge 版本：** 10.13.4.1614+
