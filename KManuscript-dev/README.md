# KManuscript Java 版

[阅文作家助手](https://write.qq.com)（write.qq.com）官方不提供作品导出功能，本项目为其补全这一缺失环节，帮助作者一键批量下载自己的稿件为 .txt。

## 功能特性

- **图形界面 (GUI)**：无需命令行，双击 `.exe` 即可运行
- 批量下载已发布分卷章节和草稿章节
- 命令行参数支持（高级用户可选）
- 自动过滤 Windows 非法文件名字符
- 断点续传（默认跳过已存在的本地文件）
- 网络错误自动重试（指数退避，最多 3 次）
- Cookie 失效检测与友好提示
- 支持仅下载草稿或仅下载已发布章节

## 快速开始（推荐：GUI 模式）

### 方式一：直接运行 .exe（无需安装 Java）

1. 下载 `KManuscript/` 文件夹
2. 登录 https://write.qq.com 作家助手网页端（QQ 登录），进入需要下载的作品主页，从浏览器地址栏复制 CBID
3. 双击 `KManuscript.exe`
4. 在界面上填写：
   - **CBID**：粘贴刚才复制的数字
   - **Cookie**：在网页按 F12 打开控制台，输入 `copy(document.cookie)` 回车，Cookie 会自动复制到剪贴板，直接粘贴到程序中
   - **保存路径**：默认留空即可，程序会在当前目录下自动创建 `Document` 文件夹；如需更换路径点击"浏览..."
5. 点击「开始下载」，等待完成

### 方式二：自行打包 .exe

```bash
cd KManuscript-dev
build-exe.bat
```

打包完成后，可执行文件位于 `KManuscript/KManuscript.exe`。

## 环境要求（开发者）

- Java 17 或更高版本（JDK，非 JRE）
- Maven 3.8+

## 编译

```bash
cd KManuscript-dev
mvn clean package
```

编译完成后，可执行 JAR 位于 `target/kmanuscript-1.0.0.jar`。

## 使用方式

### GUI 模式（双击运行，无参数）

```bash
java -jar target/kmanuscript-1.0.0.jar
```

不传入任何参数时，程序会自动弹出图形界面窗口。

### 命令行模式（带参数）

```bash
java -jar target/kmanuscript-1.0.0.jar --cbid 1234567 --cookie "你的Cookie字符串"
```

### 常用参数

| 参数 | 说明 | 默认值 |
|---|---|---|
| `--cbid` | 书籍ID（必需） | — |
| `--cookie` | 登录Cookie（必需） | — |
| `--output, -o` | 保存根目录 | `./Document`（程序所在目录下的 Document 文件夹） |
| `--overwrite` | 覆盖已存在的本地文件 | false |
| `--draft-only` | 仅下载草稿章节 | false |
| `--published-only` | 仅下载已发布的分卷章节 | false |
| `--cookie-guide` | 打印Cookie获取教程 | — |
| `--help, -h` | 显示帮助信息 | — |

### 命令行示例

```bash
# 下载全部章节到默认目录
java -jar target/kmanuscript-1.0.0.jar --cbid 1234567 --cookie "pgv_pvi=..."

# 指定保存路径
java -jar target/kmanuscript-1.0.0.jar --cbid 1234567 --cookie "pgv_pvi=..." --output "D:\\MyNovels"

# 仅下载草稿
java -jar target/kmanuscript-1.0.0.jar --cbid 1234567 --cookie "pgv_pvi=..." --draft-only

# 覆盖已存在的文件重新下载
java -jar target/kmanuscript-1.0.0.jar --cbid 1234567 --cookie "pgv_pvi=..." --overwrite
```

## Cookie 获取方法

1. 打开浏览器，访问 https://write.qq.com 并使用 QQ 账号登录作家助手网页端
2. 按 `F12` 打开开发者工具，切换到 **Console（控制台）** 标签
3. 粘贴以下代码并按回车：
   ```javascript
   copy(document.cookie)
   ```
4. 此时 Cookie 已**自动复制到剪贴板**，直接粘贴到程序的 Cookie 输入框即可，无需手动选中复制

> **注意**：Cookie 有一定的有效期，如果下载过程中提示 Cookie 失效，请重新获取。

## 输出目录结构

```
[保存根目录]
|
|----[书名]
|     |----[第一卷 xxx]
|     |     |----第一章 xxx.txt
|     |     |----第二章 xxx.txt
|     |
|     |----[第二卷 xxx]
|     |     |----第一章 xxx.txt
|     |
|     |----草稿
|           |----草稿1.txt
|           |----草稿2.txt
```

## CBID 获取方法

1. 打开浏览器，访问 https://write.qq.com 并使用 QQ 账号登录作家助手网页端
2. 点击进入需要下载的作品主页
3. 查看浏览器地址栏，URL 格式类似：
   ```
   https://write.qq.com/portal/booknovels/chaptertmp/CBID/1234****5678/
   ```
4. 复制 `CBID/` 后面的数字，这就是你的书籍 ID

## 许可证

本项目基于 SATA 协议。
