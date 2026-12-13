# 学习资料与图书分享平台 — 设计文档

日期：2026-12-13
状态：待批准

## 1. 意图与背景（Intent & Why）

课程大作业（Android 开发）。做一个"学习资料与图书分享平台"。

核心想法：**帖子就是资源分享的主题（群）**。一个人发帖之后，大家可以在帖子里放"站内资料链接"来共享学习资料；每个人有自己的**资料库**，链接可以**调用**（下载后系统打开，或对图片/文本类直接 App 内预览）；帖子正文里还能贴**外部网址**（点开跳浏览器）；帖子下面有**回复楼层**；还有**个人主页**（自己看和看别人是两套视图）。

验收方式：当堂跑起来演示 + 答辩讲解架构。

## 2. 目标 / 非目标 / 反目标

### 目标
- 跑通完整链路：注册登录 → 上传资料进资料库 → 发帖 → 帖子里放站内资料链接和外部网址 → 别人点开下载/预览 → 把资料"保存到我的资料库" → 回复讨论 → 看自己的主页 / 看别人的主页。
- 前后端都用 Java，架构分层清楚，答辩好讲。
- 演示稳定：本地服务器 + 模拟器/真机一键能跑。

### 非目标（第一版不做）
- 不做：头像图片上传、点赞收藏计数、全文搜索、消息推送、管理员后台、真实生产部署、App 内 PDF 翻页阅读（见 §5.4 预览说明）。

### 反目标（做了反而失败）
- 不为了"功能多"引入一堆第三方框架，导致演示翻车。
- 不做生产级设计（权限、防盗链、OSS、分布式等）——那是另一个项目。

## 3. 约束

- App 用 **Java**（不用 Kotlin/Compose），沿用课程 demo 风格：Activity/Fragment + XML 布局 + RecyclerView + SQLiteOpenHelper。
- 后端用 **Spring Boot 3.x（Java）+ SQLite（sqlite-jdbc）**，JDK 21（已确认机器默认 `java` 为 21，`JAVA_HOME=D:\java21`），上传文件存本地磁盘文件夹。
- 通信：HTTP + JSON（REST 风格）。
- Android 版本对齐现有 demo 的 gradle：compileSdk / targetSdk 37、minSdk 35、Java 11。
- 明文 HTTP：Manifest 开 `usesCleartextTraffic="true"` 或配 network security config（连本地服务器必须）。
- 服务器地址：模拟器用 `10.0.2.2`，真机用电脑局域网 IP（写成一个常量方便切换）。
- 上传：放宽 multipart 大小限制到 ~200MB，不限文件类型。

## 4. 方案取舍（Approaches）

### 后端
- 方案 A：JDK 内置 HttpServer —— 零依赖、秒起，但路由和 JSON 手写，代码啰嗦。
- 方案 B：Spring Boot —— 行业标准、注解清爽、简历好看，代价是 Maven + 依赖重、启动稍慢。
- **选了 B（用户拍板）**：答辩/简历更有分量、代码更规范；实现阶段负责把 Maven/依赖/启动全部配好，把风险压到最低。

### 数据模型
- 帖子与资料不是两套孤立模块，而是用"站内资料链接"统一起来。链接分两种：**站内资料引用**（下载/预览打开）和**外部网址**（跳浏览器）。

## 5. 架构与数据设计

### 5.1 总体架构
```
[Android App (Java)]  --HTTP/JSON-->  [Spring Boot 3 本地服务器 (Java)]
                                          ├── SQLite (sqlite-jdbc)  存用户/资料/帖子/回复/会话/收藏
                                          └── 磁盘 uploads/ 文件夹    存上传的文件
```

- App 是纯客户端：不直接碰服务器 SQLite，一切通过 HTTP 接口。
- App 用 SharedPreferences 存登录 token；App 本地 SQLite 仅作可选缓存（第一版建议不加）。

### 5.2 数据表（服务器 SQLite）

- **users**：id, username(唯一), password_hash, nickname, bio, created_at
- **sessions**：token(主键), user_id→users, created_at（登录生成，退出删除；不透明 token，不用 JWT）
- **materials**：id, owner_id→users(上传者), title, description, category, stored_name(服务器文件名), original_name(原名), size, created_at
- **user_materials**（保存到资料库 / 收藏）：id, user_id→users, material_id→materials, saved_at
- **posts**：id, author_id→users, title, content(正文), created_at
- **replies**：id, post_id→posts, author_id→users, content, created_at
- **post_materials**（帖子的站内资料引用）：id, post_id→posts, material_id→materials, added_by→users, created_at
  - 第一版只做"帖子级"资料引用；回复为纯文本 + 外链。

资料库语义：**"我的资料库" = 我上传的（materials.owner_id=我）∪ 我保存的（user_materials.user_id=我）**。他人主页只展示"他上传的"公开资料，不展示他保存了别人什么（收藏视为私密）。

密码：哈希加盐存储（BCrypt 或 SHA-256+salt，实现阶段定）。

### 5.3 REST 接口（示意）

认证：
- `POST /api/register` {username, password, nickname}
- `POST /api/login` {username, password} → {token, user}
- `POST /api/logout`（带 Authorization）
- `GET /api/user/{id}` → 公开信息 + 统计（用于他人主页）
- `GET /api/user/me` → 自己的信息（用于"我的"页）
- `PUT /api/user/me` {nickname, bio, password?} → 改资料/密码

帖子：
- `GET /api/posts?page=` → 帖子列表（时间倒序，不分板块）
- `POST /api/posts` {title, content, materialIds[]}
- `GET /api/posts/{id}` → 详情 + 资料引用 + 回复
- `POST /api/posts/{id}/replies` {content}
- `GET /api/users/{id}/posts` → 某人发过的帖子

资料：
- `POST /api/materials/upload` (multipart: file + title + description + category)
- `GET /api/materials?owner=&category=&q=` → 资料列表（资料库，可按分类/上传者筛选）
- `GET /api/materials/{id}` → 资料详情
- `GET /api/materials/{id}/download` → 下载文件（流式）
- `POST /api/materials/{id}/save` / `DELETE /api/materials/{id}/save` → 保存到我的资料库 / 取消
- `GET /api/user/me/library` → 我的资料库（我上传的 + 我保存的）

### 5.4 App 端结构

- **入口**：登录/注册页（未登录时）。
- **主界面**：底部 4 个 tab —— 首页（帖子）/ 资料库 / +发帖 / 我的。
- **首页**：帖子列表（RecyclerView），每条 = 标题、正文摘要、作者、回复数、时间；不分板块，时间倒序。
- **帖子详情**：正文（外链自动可点、跳浏览器）+ 站内资料引用卡片（点开进资料详情）+ 回复楼层列表 + 发回复框。
- **发帖页**：标题 + 正文 + 「插入资料」按钮（从资料库选，形成站内链接）。
- **资料库**：资料列表（可分"全部 / 我上传的 / 我保存的"切换，按分类筛选）；资料详情页含「下载」「保存到我的资料库」。
- **上传资料页**：选文件（系统文件选择器）+ 标题 + 分类 + 描述。
- **个人主页（两套视图）**：
  - **"我的"页（看自己）**：头像昵称简介、我的帖子、我的资料库（上传+保存）、编辑资料、退出登录。
  - **他人主页（点作者进入）**：头像昵称简介、TA 的帖子、TA 上传的资料（公开）；无编辑/退出，不显示其收藏。

**预览策略（"调用资料"的行为）**：
- 图片（jpg/png/gif/webp）→ App 内 ImageView 直接预览（零依赖）。
- 纯文本（txt/md）→ 拉取内容显示在 TextView（零依赖）。
- 其他（PDF/Word/PPT/压缩包）→ 下载到本地存储，`Intent` 调系统阅读器/浏览器打开。
- App 内 PDF 翻页阅读（需引入第三方 PDF 渲染库）——第一版不做，列为可选扩展。

技术点：
- 网络：OkHttp（上传下载、multipart）+ Gson（JSON）。备选：内置 HttpURLConnection + org.json（零依赖，实现阶段按需切换）。
- 列表：RecyclerView + 自定义 Adapter（沿用 week 系列写法）。
- token：登录后存 SharedPreferences，请求头带 `Authorization: Bearer <token>`。
- 下载：OkHttp 流式写文件到 app 外部存储（或 DownloadManager），完成后 `Intent` 打开。
- 外链跳转：TextView 用 Linkify 自动识别 http(s) 链接 + Intent 打开浏览器。

## 6. 构建顺序（每批都能演示）

1. 后端骨架：Spring Boot 3 + SQLite 跑起来，先做账号（注册/登录/token）+ 资料上传下载。
2. App 骨架：登录/注册页 + 底部导航 + 资料库（上传/下载跑通）。
3. 帖子：发帖 / 帖子列表 / 详情 / 回复（外链跳转）。
4. 站内资料链接 + 保存到资料库 + 预览（图片/文本）。
5. 个人主页：自己的主页 + 他人主页两套视图。
6. 打磨 + 演示脚本。

## 7. 留给实现者的自由度

- 具体 UI 样式、颜色、间距（保持贴吧风即可）。
- 密码哈希具体方案（BCrypt vs SHA-256+salt）。
- 网络库二选一（OkHttp+Gson vs HttpURLConnection+org.json）。
- 分类列表（默认：高数 / 英语 / 专业课 / 其他，可改）。
- 是否加 App 本地 SQLite 缓存（第一版建议不加）。
