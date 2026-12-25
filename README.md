# shadow-ui

一组基于 Jetpack Compose Foundation 的 Android 组件。首个使用者是 [XGO](https://github.com/EggFine/XGO)。界面使用自己的颜色、排版和交互，不需要 Material 组件或 MIUIX，也没有 LSPosed 依赖。

## 组件

| 组件 | 用途 |
| --- | --- |
| `ShadowTheme`、`ShadowText` | 明暗配色、字体层级和主题过渡 |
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
    implementation("com.eggfine.shadow:shadow-ui:0.2.2")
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

## 底部导航

在系统安全边距内使用 `ShadowNavigation`。页面边距、卡片和底栏圆角使用 `ShadowDimensions`。默认页面边距为 20dp，外层圆角为 22dp。选区向内缩进 5dp，圆角为 17dp。将回调中的底部留白放在可滚动内容的末尾，保证末项可以滚出底栏覆盖的区域。

横向拖动时，选区跟随手指，保留按下时的抓取位置。松手后选中最近的标签并弹性归位，取消手势时返回原页。悬停和按压使用局部提亮。按钮保留键盘焦点与标签选择语义。

底栏记录当前页面的绘制层，先模糊背景，再用 AGSL 按外壳和移动透镜的曲面法线偏移采样。浅色主题中，选区覆盖的图标和文字逐像素反白，建议传入单色图标。环境光仅在页面处于前台且系统允许动画时缓慢变化。硬件加速不可用时退回普通选区，手势逻辑不变。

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
