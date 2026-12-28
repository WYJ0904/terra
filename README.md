# Terra 1.0.0

通过密度函数生成变化的地形与悬浮岩体。

A custom terrain density function and world preset for Minecraft Java Edition.

[发行包](https://github.com/WYJ0904/terra/releases/tag/v1.0.0-oss.1) · [源码](https://github.com/WYJ0904/terra) · [官网](https://www.thewyj.uk)

## 安装

解压 `Terra-1.0.0-Offline.zip`，用 Python 3.10+ 在解压目录运行 `py assemble.py`。程序从本机合法客户端读取模板，在当前目录生成完整 JAR，不写入游戏目录。将 JAR 放入隔离实例的 `mods`，创建新世界并选择 Terra 预设。

## 构建与验证

Windows x64，Minecraft Java 26.4.1，Fabric Loader 0.20.1 和 JDK 25。详见 [构建步骤](BUILD.md)。仅在隔离实例和可丢弃的新存档中测试，切勿在日常存档运行测试模组。 执行 `py build.py`，将 Terra JAR 放入测试实例 mods 目录。选择新预设并检查地形。不要再分发本机游戏模板。

## 许可与维护

Original software by WYJ0904 — [https://www.thewyj.uk](https://www.thewyj.uk)

原创软件采用 [AGPL-3.0-only](LICENSE)，保留 [NOTICE](NOTICE) 中的署名与来源声明。历史 MIT 授权仍然有效。详见[署名示例](ATTRIBUTION.md)、[素材许可](ASSETS.md)及[第三方致谢](THIRD_PARTY_NOTICES.md)。

[贡献指南](CONTRIBUTING.md) · [私下报告安全问题](SECURITY.md)
