# KManuscript 阅文作家助手

[![Release](https://img.shields.io/github/v/release/Lotusland-Kioea/KManuscript)](https://github.com/Lotusland-Kioea/KManuscript/releases/latest)

[阅文作家助手](https://write.qq.com) 官方不提供作品导出功能。  
本工具帮助作者一键批量下载自己的稿件为 .txt，补全这一缺失环节。

## 下载

**直接下载最新版本（无需安装 Java）：**

👉 [点击右侧 Releases → 下载 KManuscript-v1.0.0.zip](https://github.com/Lotusland-Kioea/KManuscript/releases/latest)

解压后双击 `KManuscript.exe` 即可运行。

## 快速开始

1. 登录 [阅文作家助手网页端](https://write.qq.com)，使用 QQ 账号登录
2. 打开需要下载的作品主页，从浏览器地址栏复制 CBID
   - URL 格式：`https://write.qq.com/portal/booknovels/chaptertmp/CBID/1234****5678/`
   - 复制 `CBID/` 后面的数字即可
3. 双击 `KManuscript.exe`
4. 填写 CBID、Cookie、保存路径，点击「开始下载」
   - Cookie 获取：在网页按 F12 打开控制台，输入 `copy(document.cookie)` 回车，内容会自动复制到剪贴板
   - 保存路径默认留空即可，程序会自动创建 `Document` 文件夹

下载完成后，文件会按 `书名/分卷/章节.txt` 的结构保存。

## 致谢

本项目基于 [ImAWriter](https://github.com/nICEnnnnnnnLee/ImAWriter) 优化重构而来，原作为 Python 版本。感谢原作者的开源贡献。

## 开发者

源码位于 `KManuscript-dev/` 文件夹内，使用 Maven 构建（Java 17+）。
详细构建说明请查看 [KManuscript-dev/README.md](KManuscript-dev/README.md)。
