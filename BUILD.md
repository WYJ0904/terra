# Terra 1.0.0 源码

目标为 Windows 本机的 Minecraft Java 26.4.1、Fabric Loader 0.20.1 和 JDK 25。使用 Mojang 随游戏安装的可读类名，在已安装对应游戏和库的机器上离线编译。无需 Gradle、外部地形库或其他地形模组。

## 构建

在解压目录执行 `py build.py`。脚本使用 Python 3.10+ 标准库、本机游戏版本 JSON、客户端 JAR、libraries 和 java-runtime-epsilon 的 javac。默认实例目录为 `%APPDATA%\.minecraft\versions\26.4.1-Fabric 0.20.1`。可用 TERRA_INSTANCE 指向同版本同结构目录，TERRA_JDK 指向 JDK 根目录。build/terra 与 build/lab 是编译临时目录，请勿存放个人文件。
发行文件为 `build/Terra-1.0.0+mc26.4.1.jar`。Install-Terra.cmd 固定校验本次发行哈希。自行改动代码后请手动安装新 JAR，或在审查构建结果后更新脚本哈希。

## 实现

- Terra 注册 terra_relief:relief 密度函数。build.py 从本机原版资源继承气候、含水层、材质及维度引用，只有新预设的主世界替换 final_density。原版 normal 标签用追加方式扩展。
- Landscape 以世界种子派生的盐对全局坐标作平滑插值和两级坐标扭曲。板块、山脊、褶皱和河道采用不同采样频率。岸线在汇水区拓宽，侵蚀面随高度变化。奇观模式叠加带石柱的洞厅和不等径的悬浮岩体。岛中心和半径有界，避免跨单元截断。相近的岛形仍会出现。
- Relief 在同一个 Column.apply 中处理单点和整块采样。整块按 X、Z、Y 排序，横向噪声每列只算一次。地形与原版密度做并集和切割。低于 Y=27 直接返回基础密度。
- SurfaceHook 只在两个自定义设置键下调用 Finish，在 buildTerrain 返回时补雪、岛面、泉源、水柱及洞顶矿物。仅写当前区块。原版后续植被、结构和流体更新可能改变表面。此钩子依赖 26.4.1 的方法签名。

## 可选验收工具

`py build.py --lab` 额外生成 TerraLab.jar。它只供隔离测试使用，勿装入日常实例。示例在源码目录运行 `py tools/run.py lab-new wonder 381027 14`。必须使用不存在的目录名，该程序用本机已安装资源和独立离线测试身份启动本地单人游戏，复制指定版本的 Fabric API、Iris、Sodium 及 Littoral-4.0.zip，不访问用户世界。使用前确认 build 下只有这两份本地构建产物。
测试模组从测试工作目录的 cue 文件读取单行指令，读取后删除该文件。只在自己的受信测试目录内使用。示例依次为 `cmd gamemode spectator @a`、`cmd tp @a -171 61.58 -44 164 -25`、`shot sample`、`stats`、`quit`。不要向公共服务器发送指令。studio.log 记录位置、出生方块、性能及水柱检测。帧来自客户端主渲染目标。tools/batch.py 为本次使用的自动采集工具，在含 final01 子目录的工作目录运行，需要 FFmpeg。每个 108 帧片段的未压缩数据约 854 MiB。
退出后执行 `py tools/verify.py lab-new` 读取已保存的 TerraLab 世界，比较 WORLD_SURFACE 高度图边界差异。脚本只针对这套默认压缩格式和高度范围。Scout.java 和 Basin.java 使用 studio.log 的 salt 预选候选点，无法预测全部原版地貌和装饰，最终取景需实机确认。
本包不提供游戏本体、第三方模组和光影包。

## 免编译组装

发布目录中的 `terra-core.bin` 由 `py build.py` 生成，包含原创类、资源、预设注册与语言文件。发布时仅打包它、`assemble.py`、安装脚本和说明文件。请勿打包本机生成的完整 JAR。

运行 `py assemble.py` 前按上文设置 TERRA_INSTANCE。脚本核验原版客户端 SHA-256，从本机读取必要的维度和气候模板，按源码构建时相同的规则写入四份配置。在当前脚本旁创建 `Terra-1.0.0+mc26.4.1.jar`，拒绝覆盖已有文件。请自行把这个文件放入目标实例的 mods。只有使用默认实例时才用 Install-Terra.cmd，它不会读取自定义 TERRA_INSTANCE。
