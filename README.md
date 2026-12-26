<div align="center">

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/banner-dark.webp">
  <img src="docs/images/banner-light.webp" alt="shadow-ui，面向 Jetpack Compose 的 Android 组件库" width="100%">
</picture>

<br>
<br>

<img src="docs/images/version.svg" alt="shadow-ui 0.6.0">
<img src="docs/images/android.svg" alt="Android 13+">
<img src="docs/images/compose.svg" alt="Jetpack Compose">
<img src="docs/images/shader.svg" alt="RuntimeShader AGSL">

shadow-ui 是基于 Jetpack Compose 的 Android UI 组件库。你可以单独接入搜索框、卡片和底部导航，也可以组合使用主题、转场与玻璃折射效果。

**[接入](#接入)** &emsp; [组件](#组件) &emsp; [用法示例](#用法示例) &emsp; [常见问题](#常见问题) &emsp; [构建](#构建) &emsp; [反馈](https://github.com/EggFine/shadow-ui/issues/new)

</div>

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/app-dark.webp">
  <img src="docs/images/app-light.webp" alt="XGO 中的搜索框与分类卡片、带说明的单选行、玻璃图形与折叠说明" width="100%">
</picture>

<sub>应用示例取自 [XGO](https://github.com/EggFine/XGO) 的功能页、搜索设置和关于页。</sub>

## 组件

**页面与导航**

- **底部导航**　图标和文字上下排列。按住当前标签横向拖动，折射区域跟随手指，松手后吸附到最近的标签。支持从右到左的布局、键盘和无障碍操作。
- **页面转场**　多标签切换用 `ShadowPage`。列表和详情之间可以用 `ShadowTransition`，切换中途返回时，模糊、缩放和透明度会从当前位置反向过渡。

**搜索与设置**

- **搜索框和分类卡片**　搜索框支持清空和键盘提交。网格内同一行的卡片等高，预览区域由应用绘制，可以随设置变化。
- **选择控件**　开关支持点击和拖动。单选组的高亮会滑到新选项，并适应换行后的高度。多选项使用方形勾选框，语言等长列表可以收进底部选择面板。
- **分组和操作**　整行可点击的设置项、分段选择、等高按钮组、标签、折叠说明和确认弹窗。图标、说明和尾部操作按需组合。

**主题与玻璃**

- **明暗主题**　用 `ShadowTheme` 统一颜色和排版，主题切换时颜色平滑过渡。应用可以替换两套颜色和字体层级。
- **玻璃图形**　用两条圆头线段定义前后两层。AGSL 根据轮廓计算高光和散射，前层会偏折后层。调整端点或半径，光影也随之变化。
- **卡片与控件**　同一套材质绘制边缘、转角和雾状反光。卡片滚动时光线随位置变化，按下时边缘变亮。开关滑块会折射下方轨道，插图按自身轮廓偏移采样，文字保持清晰。

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="docs/images/more-dark.webp">
  <img src="docs/images/more-light.webp" alt="XGO 在设置分组中嵌入底栏预览、个人主页快捷入口和可跳转的变更列表" width="100%">
</picture>

<details>
<summary><b>全部组件与源码</b></summary>

| 分类 | 组件 |
| :--- | :--- |
| [主题与排版](src/main/java/com/eggfine/shadow/ui/ShadowTheme.kt) | `ShadowTheme`、`ShadowText`、`ShadowColors`、`ShadowType`、`ShadowDimensions` |
| [标题与容器](src/main/java/com/eggfine/shadow/ui/ShadowSurfaces.kt) | `ShadowCard`、`ShadowSurface`、`ShadowPageHeader` |
| [分组与行](src/main/java/com/eggfine/shadow/ui/ShadowControls.kt) | `ShadowHero`、`ShadowSection`、`ShadowRow`、`ShadowDivider` |
| [搜索](src/main/java/com/eggfine/shadow/ui/ShadowSearchField.kt) | `ShadowSearchField` |
| [分类卡片](src/main/java/com/eggfine/shadow/ui/ShadowSurfaces.kt) | `ShadowTileGrid`、`ShadowCategoryTile` |
| [单选](src/main/java/com/eggfine/shadow/ui/ShadowSelection.kt) | `ShadowRadioButton`、`ShadowOptionRow`、`ShadowOptionGroup` |
| [选择框](src/main/java/com/eggfine/shadow/ui/ShadowSelectRow.kt)与[分段选择](src/main/java/com/eggfine/shadow/ui/ShadowSegments.kt) | `ShadowSelectRow`、`ShadowSegments` |
| [外观选择](src/main/java/com/eggfine/shadow/ui/ShadowAppearancePicker.kt) | `ShadowAppearancePicker`，在卡片中点击或拖动切换跟随系统、浅色和深色。宽度不足时优先保留文字。 |
| [开关与多选](src/main/java/com/eggfine/shadow/ui/ShadowSelection.kt) | `ShadowSwitch`、`ShadowSwitchRow`、`ShadowCheckbox`、`ShadowCheckboxRow` |
| [带标签的单行输入](src/main/java/com/eggfine/shadow/ui/ShadowTextField.kt) | `ShadowTextField` 支持错误说明、禁用、占位文字与键盘选项 |
| [统计与空状态](src/main/java/com/eggfine/shadow/ui/ShadowStatistics.kt) | `ShadowMetric`、`ShadowBarChart`、`ShadowEmptyState` |
| [进度与操作反馈](src/main/java/com/eggfine/shadow/ui/ShadowProgressRing.kt) | `ShadowProgressRing`、`ShadowActionNotice` |
| [标签与按钮组](src/main/java/com/eggfine/shadow/ui/ShadowChip.kt) | `ShadowChip`、`ShadowButtonGroup` |
| [插图与内嵌表面](src/main/java/com/eggfine/shadow/ui/ShadowRefraction.kt) | `Modifier.shadowRefraction()`、`Modifier.shadowInset()` |
| [按钮与反馈](src/main/java/com/eggfine/shadow/ui/ShadowSurfaces.kt) | `ShadowButton`、`ShadowIconButton`、`ShadowDisclosure`、`ShadowConfirmation` |
| [底部弹层](src/main/java/com/eggfine/shadow/ui/ShadowSheet.kt) | `ShadowSheet` |
| [导航](src/main/java/com/eggfine/shadow/ui/ShadowNavigation.kt)与[转场](src/main/java/com/eggfine/shadow/ui/ShadowTransition.kt) | `ShadowNavigation`、`ShadowPage`、`ShadowTransition` |
| [玻璃图形](src/main/java/com/eggfine/shadow/ui/ShadowGlass.kt) | `ShadowGlass`、`GlassStroke` |

</details>

## 接入

最低支持 **Android 13（API 33）**。使用方需要启用 Jetpack Compose。组件库基于 Compose Foundation，不依赖 Material 组件、MIUIX 或 LSPosed。

当前通过 Gradle 组合构建接入，尚未发布到 Maven 仓库。将两个工程放在同一级目录，在应用仓库根目录执行以下命令。

```sh
git clone https://github.com/EggFine/shadow-ui.git ../shadow-ui
```

在应用的 `settings.gradle.kts` 中加入本地构建。

```kotlin
includeBuild("../shadow-ui")
```

在应用模块的 `build.gradle.kts` 中声明依赖。

```kotlin
dependencies {
    implementation("com.eggfine.shadow:shadow-ui:0.6.0")
}
```

> [!TIP]
> 组合构建使用本地检出的代码。团队如需固定版本，可以参考 [XGO 的接入方式](https://github.com/EggFine/XGO/blob/main/settings.gradle.kts)，用 Git 子模块记录提交。

## 用法示例

### 0.6.0 进度与操作反馈

`ShadowProgressRing` 接受 0 到 1 的进度和无障碍说明。可用中心插槽放置图标。操作提示使用 `ShadowActionNotice`，由调用方管理显示时间。

```kotlin
ShadowProgressRing(0.75f, "已选 3 项，共 4 项") {
    ShadowText("3/4")
}
ShadowActionNotice("选择已更新", "撤销", onAction = { restoreSelection() })
```

### 0.5.0 输入与统计组件

输入框的标签保持可见。校验、格式化与数据保存由调用方处理。柱状图以最大正值作为上界，空列表、全零和负数都可安全显示。列表按时间从左到右排列，点按和无障碍调整操作都会回调柱子的索引。

```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.eggfine.shadow.ui.*

@Composable
fun WeeklyCounts(values: List<Long>) {
    var title by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<Int?>(null) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ShadowTextField("标题", title, { title = it }, placeholder = "本周次数")
        if (values.isEmpty()) {
            ShadowEmptyState("暂无记录", "记录将在这里显示")
        } else {
            val active = selected?.takeIf { it in values.indices } ?: values.lastIndex
            ShadowCard {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    ShadowMetric(title.ifBlank { "本周次数" }, values[active].toString(), emphasized = true)
                    ShadowBarChart(values, "第 ${active + 1} 天，共 ${values[active]} 次",
                        Modifier.height(96.dp), active) { selected = it }
                }
            }
        }
    }
}
```

### 开关、选择框和多选项

把 `Preferences()` 放进应用的 `setContent` 即可。示例使用 `rememberSaveable` 保存界面状态，长期偏好可改由应用的数据层管理。

```kotlin
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.eggfine.shadow.ui.*

@Composable
fun Preferences() {
    var enabled by rememberSaveable { mutableStateOf(true) }
    var size by rememberSaveable { mutableIntStateOf(1) }
    var title by rememberSaveable { mutableStateOf(true) }
    var author by rememberSaveable { mutableStateOf(false) }
    ShadowTheme {
        Box(
            Modifier.fillMaxSize().background(Shadow.colors.canvas)
                .safeDrawingPadding().padding(ShadowDimensions.pageInset)
        ) {
            ShadowSection("显示") {
                ShadowSwitchRow(
                    title = "入场动画",
                    checked = enabled,
                    onCheckedChange = { enabled = it },
                )
                ShadowDivider()
                ShadowSelectRow(
                    title = "字号",
                    labels = listOf("小", "标准", "大"),
                    selectedIndex = size,
                    closeLabel = "关闭",
                    onSelected = { size = it },
                )
                ShadowDivider()
                ShadowCheckboxRow("显示标题", title, { title = it })
                ShadowCheckboxRow("显示作者", author, { author = it })
            }
        }
    }
}
```

选项较少且需要显示说明时，可以直接在卡片里放 `ShadowOptionGroup`。如果一行能放下所有选项，可以用 `ShadowSegments` 横向拖选。整行控件已经提供无障碍操作，避免再给行内图标绑定同一个点击事件。

<details>
<summary><b>搜索与分类卡片</b></summary>

在 `ShadowTheme` 内调用。应用负责筛选、跳转和预览内容。把网格提供的 `cell` 传给卡片，可以保留同一行的宽度和高度约束。分类卡片会自动处理预览插图的折射，使用透明背景的绘图即可。

```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.eggfine.shadow.ui.*

@Composable
fun Categories(
    names: List<String>,
    open: (String) -> Unit,
    preview: @Composable (String) -> Unit,
) {
    val query = rememberTextFieldState()
    val visible = names.filter { it.contains(query.text, ignoreCase = true) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ShadowSearchField(query, "搜索功能", "清空搜索")
        ShadowTileGrid(count = visible.size) { index, cell ->
            val name = visible[index]
            ShadowCategoryTile(name, "查看设置", { open(name) }, cell) {
                preview(name)
            }
        }
    }
}
```

</details>

<details>
<summary><b>底部导航与页面留白</b></summary>

底栏的触控区域高 58 dp，水平边距为 20 dp。在系统安全区域内放置导航，把 `bottomPadding` 加在滚动内容末尾。图标由应用提供，`selected` 表示当前标签是否选中。

```kotlin
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import com.eggfine.shadow.ui.*

@Composable
fun MainTabs(
    icon: @Composable (index: Int, selected: Boolean) -> Unit,
    pageContent: @Composable (Int) -> Unit,
) {
    var tab by rememberSaveable { mutableIntStateOf(0) }
    ShadowNavigation(
        labels = listOf("首页", "功能", "关于"),
        selectedIndex = tab,
        onSelected = { tab = it },
        icon = icon,
        modifier = Modifier.fillMaxSize().safeDrawingPadding(),
    ) { bottomPadding ->
        ShadowPage(tab) { page ->
            Column(
                Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                    .padding(bottom = bottomPadding)
            ) {
                pageContent(page)
            }
        }
    }
}
```

</details>

<details>
<summary><b>玻璃图形</b></summary>

`GlassStroke` 的起点和终点使用 0 到 1 的归一化坐标，两点不能重合。半径按短边计算，大于 0 且不超过 0.5。为图形指定尺寸，背景色应与所在表面一致。

```kotlin
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.eggfine.shadow.ui.*

@Composable
fun GlassMark() {
    ShadowGlass(
        front = GlassStroke(Offset(.31f, .23f), Offset(.69f, .77f), .097f),
        back = GlassStroke(Offset(.23f, .77f), Offset(.77f, .23f), .084f),
        modifier = Modifier.size(160.dp),
    )
}
```

</details>

## 常见问题

<details>
<summary><b>为什么预览里只有轮廓，看不到折射？</b></summary>

玻璃效果需要硬件加速。软件绘制或着色器不可用时，`ShadowGlass` 会改用矢量轮廓，底栏用短线标记选中项。请在启用硬件加速的真机或模拟器中检查光影。

</details>

<details>
<summary><b>底栏会持续重绘吗？</b></summary>

底栏记录当前页面的绘制层，先模糊背景，再沿标签上方的曲线偏移采样。环境光只在页面处于前台且系统允许动画时缓慢变化。独立的 `ShadowGlass` 在入场结束后没有常驻动画。

</details>

<details>
<summary><b>最后一行设置被底栏挡住了怎么办？</b></summary>

给 `LazyColumn` 的 `contentPadding` 加上回调传入的 `bottomPadding`。使用普通 `Column` 时，像上面的示例一样把底部留白放在 `verticalScroll` 之后，末项就能滚到导航栏上方。

</details>

## 构建

准备 Android SDK Platform 37.2 和兼容 Gradle Wrapper 的 JDK。在 shadow-ui 仓库根目录运行以下命令，Windows 下将 `./gradlew` 换成 `gradlew.bat`。

```sh
./gradlew assembleRelease testDebugUnitTest lintDebug
```

AAR 位于 `build/outputs/aar/shadow-ui-release.aar`。单元测试覆盖玻璃线段参数、标签坐标、开关拖动边界和从右到左的映射。视觉效果需要在设备上检查。

## 项目与反馈

[查看 XGO 中的实际用法](https://github.com/EggFine/XGO/tree/main/app/src/main/java/com/eggfine/xgo) 或 [提交问题](https://github.com/EggFine/shadow-ui/issues/new)。反馈视觉问题时，请附上 Android 版本、明暗模式、复现步骤和截图。
