# 学习资料与图书分享平台

课程大作业。一个学习资料与图书分享平台，核心玩法是「**帖子 = 资源分享群**」：发帖之后，大家在帖子里挂资料链接共享学习资料，也可以贴外部网址、盖楼回复；每个人有自己的资料库和个人主页。前后端都用 Java。

## 一、技术栈

| 端 | 技术 |
|---|---|
| 后端 | Spring Boot 3.4 + SQLite（JDBC）+ 本地文件存储，Java 21 |
| App | Android（Java + XML + RecyclerView），OkHttp + Gson 联网 |
| 通信 | HTTP + JSON（REST），明文 HTTP（本地演示） |

## 二、项目结构

```
Final Project/
├── backend/    # 后端（Spring Boot 工程，独立 Gradle）
├── android/    # App（Android Studio 工程，独立打开）
└── docs/       # 设计文档、实施计划、演示脚本、Postman 测试集合
```

## 三、环境要求

- **JDK 21**（后端需要，本机 `JAVA_HOME=D:\java21`）。
- **Android Studio** + Android SDK 37（App 的 `compileSdk/targetSdk=37`、`minSdk=35`）。
- 一个安卓**模拟器**（推荐）或真机。

## 四、启动后端

1. 打开终端，进入 `backend/` 目录。
2. 运行（首次会下载依赖）：
   - **PowerShell**：`.\gradlew.bat bootRun`
   - **Git Bash**：`./gradlew bootRun`
3. 看到 `Started ShareApplication` 即成功，监听 **8080** 端口。
4. 验证：浏览器打开 `http://localhost:8080/api/health`，返回 `{"status":"ok"}`。

> ⚠️ **只有「跑后端测试」才需要设环境变量**（见第九节）。启动服务器不需要。

## 五、运行 App

1. Android Studio 打开 `android/` 目录。
2. 点 Run 部署到模拟器（或真机）。
3. App 地址在 `android/app/src/main/java/com/example/share/api/ApiClient.java`：
   - **模拟器**：默认 `http://10.0.2.2:8080`（已配好）。
   - **真机**：改成电脑局域网 IP，如 `http://192.168.x.x:8080`，手机和电脑连同一 WiFi。

### 模拟器连不上怎么办（"无法连接"）

偶尔模拟器的 NAT 会抽风（表现为 App 一直转圈然后提示无法连接）。两种解法，按顺序试：

1. **冷启动模拟器**：Android Studio → Device Manager → 该模拟器右侧下拉 → **Cold Boot Now**（最有效）。
2. **用 adb 反向隧道**（绕开 NAT）：
   ```
   adb reverse tcp:8080 tcp:8080
   ```
   然后把 `ApiClient.java` 里的 `BASE_URL` 改成 `http://127.0.0.1:8080`，重新 Run。

## 六、功能使用说明

| 功能 | 入口 | 说明 |
|---|---|---|
| 注册 / 登录 | 启动即登录页 → 底部「注册新账号」 | 密码加盐 SHA-256 存储 |
| 发帖 | 底部导航「发帖」 | 标题 + 正文，正文里贴 `http://` 外链可点跳浏览器 |
| 挂资料链接 | 发帖页「插入资料链接」 | 从资料库多选，发布后帖子详情里可点开 |
| 帖子列表 / 详情 / 回复 | 首页 | 贴吧式：列表 → 详情 → 楼中回复 |
| 上传资料 | 底部「资料库」→「上传资料」 | 选文件 + 标题/分类/描述 |
| 下载 / 预览 | 资料库点某项 → 详情 | 图片/文本 App 内预览，其余下载后用系统打开 |
| 保存到资料库 | 资料详情「保存到我的资料库」 | 我的资料库 = 我上传的 + 我保存的 |
| 个人主页 | 底部「我的」 | 看自己：帖子 + 资料库 + 编辑 + 退出 |
| 他人主页 | 点任意作者昵称 | 看 TA 的帖子和资料数 |

## 七、API 接口（Postman 测试）

完整测试集合在 `docs/postman-collection.json`，用 Postman **Import** 导入即可。

核心接口一览（Base URL `http://localhost:8080`）：

- 认证：`POST /api/register`、`POST /api/login`、`POST /api/logout`、`GET/PUT /api/user/me`
- 用户：`GET /api/user/{id}`、`GET /api/users/{id}/posts`
- 帖子：`GET /api/posts`、`POST /api/posts`、`GET /api/posts/{id}`、`POST /api/posts/{id}/replies`
- 资料：`POST /api/materials/upload`、`GET /api/materials`、`GET /api/materials/{id}`、`GET /api/materials/{id}/download`、`POST/DELETE /api/materials/{id}/save`
- 我的资料库：`GET /api/user/me/library`

> 带 `(需登录)` 的接口要加请求头 `Authorization: Bearer <token>`（登录接口会返回 token）。

## 八、数据存储位置

- **上传的文件**：`backend/uploads/` 目录（服务器把文件重命名为随机 UUID，原始文件名存在数据库）。
- **数据库**：`backend/share.db`（SQLite 单文件，存用户、帖子、回复、资料元数据、收藏等）。
- 想换位置：改 `backend/src/main/resources/application.properties` 里的 `app.upload.dir` 和 `app.db.path`。

## 九、运行后端测试

后端有 33 个自动化测试。**因为本机 Windows 用户名是中文，Gradle 跑测试 worker 会报错**，需要先把 Gradle 缓存指到 ASCII 路径：

```powershell
$env:GRADLE_USER_HOME = "D:\gradle"
.\gradlew.bat test
```

（Git Bash：`GRADLE_USER_HOME=D:/gradle ./gradlew test`）

## 十、常见问题 FAQ

| 现象 | 原因 & 解决 |
|---|---|
| App 提示「无法连接 / 网络错误」 | 后端没启动，或模拟器 NAT 抽风。先 `curl http://localhost:8080/api/health` 确认后端；再冷启动模拟器或走 adb reverse（第五节） |
| Postman/curl 注册返回 400 | Windows 终端用 GBK 编码发中文把 JSON 弄坏了。用 App 测，或 curl 里先用 ASCII 测试，中文用 UTF-8 文件方式发 |
| 跑后端测试报 `ClassNotFoundException: GradleWorkerMain` | 中文用户名路径问题，按第九节设 `GRADLE_USER_HOME=D:\gradle` |
| 改了表结构后测试报错 | 旧 `share.db`/`test-share.db` 还是旧表结构，删掉重跑（会重新建表） |
| 上传的文件去哪了 | `backend/uploads/` 目录，文件名是随机 UUID |

## 附：演示脚本

完整的双账号演示流程（注册 → 上传 → 发帖挂资料 → 下载 → 保存 → 回复 → 看主页）见 `docs/superpowers/plans/2026-12-13-demo-script.md`。
