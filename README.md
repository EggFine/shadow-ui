# shadow-ui

一组基于 Jetpack Compose Foundation 的 Android 组件。首个使用者是 [XGO](https://github.com/EggFine/XGO)。界面使用自己的颜色、排版和交互，不需要 Material 组件或 MIUIX，也没有 LSPosed 依赖。

## 组件

| 组件 | 用途 |
| --- | --- |
| `ShadowTheme`、`ShadowText` | 明暗配色、字体层级和主题过渡 |
| `ShadowSurface`、`ShadowPageHeader` | 圆角分组和带返回、操作插槽的页面标题 |
| `ShadowSearchField` | 支持清空、键盘搜索和焦点反馈的受控搜索框 |
| `ShadowTileGrid`、`ShadowCategoryTile` | 等高分类入口，通过插槽自定义随设置变化的预览 |
| `ShadowOptionRow` | 支持整行选择、说明文字和无障碍语义的单选行 |
| `ShadowButton`、`ShadowIconButton` | 主按钮、次按钮和有无障碍说明的图标按钮 |
| `ShadowConfirmation`、`ShadowDisclosure` | 确认弹窗与受控展开行 |
| `ShadowSheet` | 底部弹层，固定标题与关闭操作，长内容可滚动 |
| `ShadowSection`、`ShadowRow`、`ShadowDivider` | 设置分组、图标插槽、说明与操作 |
| `ShadowSwitchRow`、`ShadowSegments` | 整行可点的开关、单选分段控件，包含无障碍语义 |
| `ShadowHero`、`ShadowGlass` | 标题与自定义图形。两条圆头线段定义玻璃的几何形状 |
| `ShadowTransition` | 在两页之间改变清晰度、缩放与透明度，支持中途返回 |
| `ShadowNavigation`、`ShadowPage` | 带折射效果的底栏和可中断的页面转场，支持多个标签和从右到左的布局 |

## 接入

开发阶段采用 Gradle 组合构建。将两个工程放在同一级目录，在使用方的 `settings.gradle.kts` 中加入以下代码。

```kotlin
includeBuild("../shadow-ui")
```

在开启 Compose 的 Android 模块中声明依赖。组合构建会根据项目名称和 group 匹配本地工程，当前没有发布到 Maven 仓库。

```kotlin
dependencies {
    implementation("com.eggfine.shadow:shadow-ui:0.3.1")
}
```

在可组合函数中使用状态受控的组件。

```kotlin
@Composable
fun Settings(enabled: Boolean, onChange: (Boolean) -> Unit) {
    ShadowTheme {
        ShadowSection("显示") {
            ShadowSwitchRow(
                title = "入场动画",
                checked = enabled,
                onCheckedChange = onChange,
            )
        }
    }
}
```

## 搜索与分类

搜索框接收调用方的 `TextFieldState`。分类组件只负责网格、交互和排版，预览、筛选与跳转由使用方控制。

```kotlin
@Composable
fun Categories(names: List<String>, open: (String) -> Unit, preview: @Composable (String) -> Unit) {
    val query = rememberTextFieldState()
    val visible = names.filter { it.contains(query.text, ignoreCase = true) }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ShadowSearchField(query, "搜索功能", "清空搜索")
        ShadowTileGrid(count = visible.size) { index, cell ->
            val name = visible[index]
            ShadowCategoryTile(name, "查看设置", { open(name) }, cell) { preview(name) }
        }
    }
}
```

## 底部导航

在系统安全边距内使用 `ShadowNavigation`。标签内的图标和文字上下排列，触控区域高 58dp。底栏与页面共用 20dp 水平边距，背景直接融入页面。将回调中的底部留白放在可滚动内容的末尾，保证末项可以滚出底栏覆盖的区域。

横向拖动时，选区跟随手指，保留按下时的抓取位置。松手后选中最近的标签并弹性归位，取消手势时返回原页。悬停和按压使用局部提亮。按钮保留键盘焦点与标签选择语义。

底栏记录当前页面的绘制层，先模糊背景，再沿当前标签上方弯折的细线用 AGSL 偏移采样。拖动时细线和局部折射一起移动，图标与文字始终保留主题配色。环境光仅在页面处于前台且系统允许动画时缓慢变化。硬件加速不可用时以短线标出当前标签，手势逻辑不变。

```kotlin
ShadowNavigation(
    labels = listOf("首页", "功能", "关于"),
    selectedIndex = page,
    onSelected = { page = it },
    icon = { index, selected -> AppIcon(index, selected) },
) { bottomPadding ->
    ShadowPage(page) { index -> AppPage(index, bottomPadding) }
}
```

## 玻璃图形

`GlassStroke` 的端点位于 0 到 1 的单位正方形中，半径是短边的比例。组件需要明确尺寸和纯色背景。AGSL 按每个像素到两条轴线的距离计算表面法线、边缘与雾状散射，前层会偏折后层的采样坐标。几何变化会改变光影。入场结束后没有常驻动画，软件绘制时退回矢量轮廓。

```kotlin
ShadowGlass(
    front = GlassStroke(Offset(.31f, .23f), Offset(.69f, .77f), .097f),
    back = GlassStroke(Offset(.23f, .77f), Offset(.77f, .23f), .084f),
    modifier = Modifier.size(160.dp),
)
```

## 构建

最低 Android 13（API 33）。使用 Android SDK Platform 37.2 和仓库中的 Gradle Wrapper。Windows 使用 `gradlew.bat`。

```sh
./gradlew assembleDebug testDebugUnitTest lintDebug
```

AAR 位于 `build/outputs/aar/`。单元测试覆盖几何输入，运行时的光影效果需在开启硬件加速的设备或模拟器中检查。
