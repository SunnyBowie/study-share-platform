# 学习资料与图书分享平台 实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 从零搭出一个能当堂演示的"学习资料与图书分享平台"——Java 安卓客户端 + Spring Boot 本地后端 + SQLite，跑通"注册登录 → 上传资料 → 发帖挂资料链接 → 下载/预览 → 回复 → 个人主页"完整链路。

**Architecture:** 分两个子系统，顺序构建。后端先做（可独立用 curl/JUnit 验证），App 后做（连后端联调）。后端 Spring Boot 3.4 + JdbcTemplate + SQLite，文件存磁盘 `uploads/`；App 用 OkHttp+Gson 调 REST 接口，SharedPreferences 存 token。

**Tech Stack:** 后端 Spring Boot 3.4.x / Gradle wrapper (8.14) / JDK 21 / sqlite-jdbc / JdbcTemplate；App Java 11 / XML 布局 / OkHttp / Gson / RecyclerView / BottomNavigationView / Material。

**Spec:** `docs/superpowers/specs/2026-12-13-study-share-platform-design.md`（本计划从 spec 推演，两者一起读）

## Global Constraints

- App 用 **Java**，不用 Kotlin/Compose；布局用 XML（沿用 week 系列 demo 风格）。
- Android：compileSdk 37、targetSdk 37、minSdk 35、Java 11（对齐现有 demo 的 gradle）。
- 后端：Spring Boot 3.4.x、Java 21、Gradle wrapper（本机无 Maven/全局 Gradle，wrapper 从现有 demo 复制再改版本号）。
- 明文 HTTP：App 的 Manifest 必须 `android:usesCleartextTraffic="true"` + `INTERNET` 权限。
- 服务器地址写成一个常量 `BASE_URL`：模拟器 `http://10.0.2.2:8080`，真机 `http://<电脑局域网IP>:8080`。
- 上传上限 ~200MB（`spring.servlet.multipart.max-file-size=200MB`，`max-request-size=210MB`）。
- 密码：加盐 SHA-256（自定义 `PasswordHasher`，不用 Spring Security，不加额外依赖）。
- token：不透明会话 token，存 `sessions` 表，请求头 `Authorization: Bearer <token>`。
- 版本控制：不强制 git。若用户要版本控制，再 `git init` 并按任务提交；否则仅用"验证通过"作为检查点。

## API Contract（后端与 App 共用的接口契约，两边任务都按这个对齐）

对象形状：
- `User`: `{id, username, nickname, bio, materialCount, postCount}`
- `Material`: `{id, ownerId, ownerName, title, description, category, originalName, size, createdAt}`
- `PostSummary`: `{id, title, content, authorId, authorName, replyCount, materialCount, createdAt}`
- `PostDetail`: `{id, title, content, authorId, authorName, createdAt, materials:[Material], replies:[Reply]}`
- `Reply`: `{id, postId, authorId, authorName, content, createdAt}`
- 所有带 `(auth)` 的接口都要带 `Authorization: Bearer <token>`，失败返回 401。

端点：
- `POST /api/register` {username,password,nickname} → 201 User；重名 → 409
- `POST /api/login` {username,password} → 200 `{token, user}`；错 → 401
- `POST /api/logout` (auth) → 200
- `GET  /api/user/me` (auth) → User
- `PUT  /api/user/me` (auth) {nickname,bio,password?} → User
- `GET  /api/user/{id}` → User
- `GET  /api/users/{id}/posts` → [PostSummary]
- `POST /api/materials/upload` (auth, multipart: file,title,description,category) → 201 Material
- `GET  /api/materials?owner=&category=&q=` → [Material]
- `GET  /api/materials/{id}` → Material
- `GET  /api/materials/{id}/download` → 文件字节流（`Content-Disposition: attachment`）
- `POST /api/materials/{id}/save` (auth) → 200；`DELETE` 同路径 → 200（幂等，不重复插）
- `GET  /api/user/me/library` (auth) → [Material]（我上传的 ∪ 我保存的）
- `GET  /api/posts?page=` → [PostSummary]
- `POST /api/posts` (auth) {title,content,materialIds:[]} → Post
- `GET  /api/posts/{id}` → PostDetail
- `POST /api/posts/{id}/replies` (auth) {content} → Reply
- `GET  /api/health` → `{"status":"ok"}`

## Review Focus

以下输入/边界是 spec 没明说但"合理用户会踩"的，各配一个测试钉进对应任务：

1. **重复用户名注册** → 返回 409，不重复插行、不 500。→ Task A3 测试。
2. **下载/详情一个不存在的资料 id** → 404，不是空文件或 500。→ Task A4 测试。
3. **重复保存同一资料** → 幂等，`user_materials` 不产生重复行。→ Task A6 测试。
4. **帖子正文里的裸 URL**（`http(s)://`）要被识别为外链、跳浏览器；**没带 `http` 的文本**（如 `www.x.com`）不能当外链崩溃。→ Task B5 验证 + Task A5 不做任何 URL 改写（纯文本原样存储）。
5. **token 缺失/过期/伪造** → 任何 (auth) 接口返回 401，App 收到 401 跳登录页而非崩溃。→ Task A3 测试 + Task B2/B3 验证。

## File Structure

```
Final Project/
├── backend/                    # Spring Boot 后端（独立 Gradle 工程）
│   ├── build.gradle, settings.gradle, gradle/wrapper/…
│   └── src/main/java/com/example/share/
│       ├── ShareApplication.java
│       ├── config/AppConfig.java        # DataSource(JdbcTemplate) bean + 建表 DDL
│       ├── config/WebConfig.java        # CORS + multipart 配置
│       ├── model/  User.java Material.java Post.java Reply.java
│       ├── dao/    UserDao.java SessionDao.java MaterialDao.java PostDao.java ReplyDao.java UserMaterialDao.java
│       ├── service/AuthService.java MaterialService.java PostService.java UserService.java
│       ├── controller/AuthController.java MaterialController.java PostController.java UserController.java
│       └── util/PasswordHasher.java
│   └── src/main/resources/application.properties
├── android/                    # Android Studio 工程（独立打开）
│   └── app/src/main/
│       ├── AndroidManifest.xml
│       ├── java/com/example/share/
│       │   ├── MainActivity.java            # 底部导航宿主 + 4 tab
│       │   ├── api/ApiClient.java ApiService.java
│       │   ├── api/model/ User.java Material.java Post.java Reply.java
│       │   ├── util/SessionManager.java
│       │   ├── ui/login/LoginActivity.java RegisterActivity.java
│       │   ├── ui/home/HomeFragment.java PostDetailActivity.java CreatePostActivity.java
│       │   ├── ui/materials/MaterialsFragment.java MaterialDetailActivity.java UploadMaterialActivity.java
│       │   ├── ui/profile/ProfileFragment.java UserProfileActivity.java EditProfileActivity.java
│       │   └── adapter/PostAdapter.java MaterialAdapter.java ReplyAdapter.java
│       └── res/layout/, values/, menu/…
└── docs/superpowers/…
```

---

## Phase 0 — 初始化

### Task 0: 目录骨架与后端/前端工程占位

**Files:**
- Create: `backend/`（Spring Boot 工程骨架，含 gradle wrapper）
- Create: `android/`（Android 工程骨架）
- Create: `.gitignore`（忽略 `backend/build/`、`android/**/build/`、`*.iml`、`local.properties`、`uploads/`）

**Interfaces:**
- Produces: 两个可独立打开的工程目录；`backend` 可 `gradlew bootRun`，`android` 可 `gradlew assembleDebug`。

- [ ] **Step 1**：从 `D:/project/Android/week12_demo1_SQlite` 复制 gradle wrapper 四件套（`gradlew`、`gradlew.bat`、`gradle/wrapper/gradle-wrapper.jar`、`.properties`）到 `backend/`，把 `distributionUrl` 改为 Gradle 8.14；`android/` 用同样 wrapper（保持 9.5 或 8.14 均可，能 assembleDebug 即可）。
- [ ] **Step 2**：写 `backend/build.gradle`（Spring Boot 3.4.x 插件、Java 21、依赖 starter-web + starter-jdbc + sqlite-jdbc + starter-test）与 `settings.gradle`、`application.properties`。
- [ ] **Step 3**：写 `backend/ShareApplication.java`（`@SpringBootApplication` + 一个 `GET /api/health` 返回 `{"status":"ok"}`）。
- [ ] **Step 4**：写 `android/` 工程骨架（`settings.gradle`、`app/build.gradle`、`AndroidManifest.xml` 带 INTERNET + cleartext、`MainActivity` 空壳 + 一个占位 layout）。
- [ ] **Step 5**：验证两个工程分别能构建。运行 `cd backend && ./gradlew test`（通过，health 测试通过）；`cd android && ./gradlew assembleDebug`（BUILD SUCCESSFUL）。

---

## Phase A — 后端

### Task A1: SQLite 数据源 + 建表

**Files:**
- Create: `backend/src/main/java/com/example/share/config/AppConfig.java`
- Test: `backend/src/test/java/com/example/share/config/SchemaTest.java`

**Interfaces:**
- Produces: `DataSource` bean（指向文件 `share.db`）、`JdbcTemplate` bean；`AppConfig.initSchema()` 执行 §5.2 全部建表 DDL。

- [ ] **Step 1**：写失败测试 `SchemaTest.tablesExist()`——用 `JdbcTemplate` 查 `sqlite_master`，断言存在 `users, sessions, materials, user_materials, posts, replies, post_materials` 七张表。
- [ ] **Step 2**：跑测试，预期 FAIL（表不存在）。
- [ ] **Step 3**：实现 `AppConfig`——`SQLiteDataSource` 指向 `share.db`，`JdbcTemplate` bean，启动时 `CREATE TABLE IF NOT EXISTS …`（含各表列与主键，外键可省）。
- [ ] **Step 4**：跑测试，预期 PASS。
- [ ] **Step 5**：验证 `./gradlew test` 全绿。

### Task A2: 密码哈希 + User/Session DAO

**Files:**
- Create: `backend/.../util/PasswordHasher.java`
- Create: `backend/.../dao/UserDao.java`、`dao/SessionDao.java`
- Create: `backend/.../model/User.java`
- Test: `backend/src/test/java/com/example/share/service/PasswordHasherTest.java`、`dao/UserDaoTest.java`

**Interfaces:**
- Produces:
  - `PasswordHasher.hash(String password) -> String`（格式 `salt:hash`）、`PasswordHasher.verify(String password, String stored) -> boolean`
  - `UserDao.insert(User) -> long id`、`UserDao.findByUsername(String) -> User`、`UserDao.findById(long) -> User`、`UserDao.update(User) -> boolean`
  - `SessionDao.create(long userId) -> String token`、`SessionDao.findUserByToken(String) -> Long userId`、`SessionDao.delete(String) -> void`
  - `User{id,username,passwordHash,salt,nickname,bio,createdAt}`（内部字段）

- [ ] **Step 1**：写 `PasswordHasherTest`——`hash` 两次结果不同（盐随机）、`verify(正确的密码, stored)` 为 true、`verify(错的密码, stored)` 为 false。
- [ ] **Step 2**：写 `UserDaoTest`——insert 后 `findById` 取回相同 username/nickname；`findByUsername` 命中；重复 username insert 抛异常或返回 -1。
- [ ] **Step 3**：跑测试，预期 FAIL。
- [ ] **Step 4**：实现 `PasswordHasher`（`SecureRandom` 16 字节盐 + `MessageDigest SHA-256`）与 `UserDao`/`SessionDao`（JdbcTemplate，SQL 手写）。
- [ ] **Step 5**：跑测试，预期 PASS。

### Task A3: 认证接口（register/login/logout/me）

**Files:**
- Create: `backend/.../service/AuthService.java`、`controller/AuthController.java`
- Test: `backend/src/test/java/com/example/share/controller/AuthControllerTest.java`

**Interfaces:**
- Consumes: Task A2 的 DAO/哈希。
- Produces: `AuthService.register(username,password,nickname) -> User`（重名抛 `DuplicateException`→409）；`login(username,password) -> String token`（错密码抛 `AuthException`→401）；`logout(token)`；`getUserByToken(token) -> User`。

- [ ] **Step 1**：写 MockMvc 测试 `AuthControllerTest`：register 返回 201 且 body 有 `id`；同 username 再 register 返回 409；login 正确返回 200 且 body 有 `token`；login 错密码 401；带有效 token 调 `GET /api/user/me` 返回 200；带伪造 token 返回 401。
- [ ] **Step 2**：跑测试，预期 FAIL。
- [ ] **Step 3**：实现 `AuthService` + `AuthController`（`@PostMapping` 等），token 生成用 `UUID.randomUUID()`。
- [ ] **Step 4**：跑测试，预期 PASS。

### Task A4: 资料上传/下载/列表/详情

**Files:**
- Create: `backend/.../dao/MaterialDao.java`、`service/MaterialService.java`、`controller/MaterialController.java`、`model/Material.java`
- Test: `backend/src/test/java/com/example/share/controller/MaterialControllerTest.java`

**Interfaces:**
- Consumes: Task A3 的 `getUserByToken`。
- Produces:
  - `MaterialDao.insert(Material) -> long`、`findById(long)`、`list(ownerId?, category?, q?) -> List<Material>`
  - `MaterialService.saveFile(MultipartFile) -> storedName`（写入 `uploads/`）、`loadFile(storedName) -> File`
  - `MaterialController`：四个端点（见 API Contract）

- [ ] **Step 1**：写 MockMvc 测试：upload（multipart）返回 201 且落盘文件存在、DB 有行；`GET /api/materials/{id}` 返回正确 title；`GET /api/materials/{id}/download` 返回字节与上传一致；`GET /api/materials/{不存在}` 返回 404；list 按 category 过滤正确。
- [ ] **Step 2**：跑测试，预期 FAIL。
- [ ] **Step 3**：实现 DAO/Service/Controller；download 用 `ResponseEntity<Resource>` 带 `Content-Disposition: attachment`。
- [ ] **Step 4**：跑测试，预期 PASS。

### Task A5: 帖子 + 回复

**Files:**
- Create: `backend/.../dao/PostDao.java`、`dao/ReplyDao.java`、`service/PostService.java`、`controller/PostController.java`、`model/Post.java`、`model/Reply.java`
- Test: `backend/src/test/java/com/example/share/controller/PostControllerTest.java`

**Interfaces:**
- Consumes: Task A3 的 token 校验。
- Produces: `PostDao.insert/create/list(detail)`、`ReplyDao.insert/listByPost`；`PostController` 端点见 API Contract（`GET /api/posts` 返回时间倒序，带 replyCount/materialCount）。

- [ ] **Step 1**：写 MockMvc 测试：发帖返回 201；列表倒序（后发在前）且含 `replyCount`；给帖子加回复后 `GET /api/posts/{id}` 的 `replies` 含该条；正文含 `http://…` 的帖子原文原样返回（不被改写）。
- [ ] **Step 2**：跑测试，预期 FAIL。
- [ ] **Step 3**：实现 DAO/Service/Controller。
- [ ] **Step 4**：跑测试，预期 PASS。

### Task A6: 站内资料链接 + 保存到资料库

**Files:**
- Create: `backend/.../dao/UserMaterialDao.java`
- Modify: `PostDao.java`（挂 materialIds）、`MaterialController.java`（save/unsave/library）、`PostService.java`
- Test: `backend/src/test/java/com/example/share/controller/LinkAndSaveTest.java`

**Interfaces:**
- Consumes: Task A4/A5。
- Produces: `UserMaterialDao.save(userId, materialId)`（幂等）、`unsave`、`listLibrary(userId)`（上传 ∪ 保存，去重）；`POST /api/posts` 落 `post_materials`；`GET /api/posts/{id}` 返回 `materials`。

- [ ] **Step 1**：写测试：发帖带 `materialIds:[id]` 后详情 `materials` 含该资料；`POST /api/materials/{id}/save` 两次后 `GET /api/user/me/library` 只返回一份（幂等）；library 同时含"我上传的"和"我保存的"。
- [ ] **Step 2**：跑测试，预期 FAIL。
- [ ] **Step 3**：实现。
- [ ] **Step 4**：跑测试，预期 PASS。

### Task A7: 用户资料接口（user/{id}、users/{id}/posts、PUT user/me）

**Files:**
- Create: `backend/.../controller/UserController.java`、`service/UserService.java`
- Test: `backend/src/test/java/com/example/share/controller/UserControllerTest.java`

**Interfaces:**
- Consumes: Task A3/A5。
- Produces: `GET /api/user/{id}`（含 materialCount/postCount）、`GET /api/users/{id}/posts`、`PUT /api/user/me`（改 nickname/bio/可选 password）。

- [ ] **Step 1**：写测试：`GET /api/user/{id}` 返回正确 nickname 与计数；`GET /api/users/{id}/posts` 只含该用户帖子；`PUT /api/user/me` 改 nickname 后 `GET /api/user/me` 反映变更；改密码后旧密码 login 401、新密码 200。
- [ ] **Step 2**：跑测试，预期 FAIL。
- [ ] **Step 3**：实现。
- [ ] **Step 4**：跑测试，预期 PASS。

**Phase A 出口验证**：`cd backend && ./gradlew test` 全绿；`./gradlew bootRun` 后 `curl http://localhost:8080/api/health` 返回 ok。

---

## Phase B — Android App

> Android 任务以"编译通过 + 真机/模拟器手测"为验证手段，不写 Espresso UI 自动化（课程作业取舍）；纯逻辑（JSON 解析、模型）写 JVM 单测。

### Task B1: App 骨架 + 网络配置

**Files:**
- Create: `android/app/src/main/AndroidManifest.xml`、`MainActivity.java`（空壳）、`res/layout/activity_main.xml`
- Create: `android/app/build.gradle`（依赖 appcompat/material/recyclerview/okhttp/gson/constraintlayout）

**Interfaces:**
- Produces: 可安装运行的空 App；`BASE_URL` 常量定义处（`ApiClient` 里，Task B2 落地）。

- [ ] **Step 1**：Manifest 加 `<uses-permission android:name="android.permission.INTERNET"/>` + application 标签 `android:usesCleartextTraffic="true"`。
- [ ] **Step 2**：写 `app/build.gradle` 依赖与 defaultConfig（minSdk 35 / target 37 / compile 37 / Java 11）。
- [ ] **Step 3**：跑 `cd android && ./gradlew assembleDebug`，预期 BUILD SUCCESSFUL。

### Task B2: 网络层 + 模型 + SessionManager

**Files:**
- Create: `android/app/src/main/java/com/example/share/api/ApiClient.java`、`ApiService.java`、`api/model/{User,Material,Post,Reply}.java`、`util/SessionManager.java`
- Test: `android/app/src/test/java/com/example/share/api/ModelParseTest.java`

**Interfaces:**
- Produces:
  - `ApiClient.BASE_URL`（`http://10.0.2.2:8080`）、`ApiClient.ok()`、`ApiClient.get/post/put/delete/upload/download` 底层封装（自动带 token header）
  - `ApiService` 方法：`register/login/logout/me/updateMe/getUser`、`getPosts/createPost/getPost/reply`、`getMaterials/getMaterial/uploadMaterial/download/save/unsave/myLibrary`
  - `SessionManager`：`saveToken/getToken/clear`
  - 模型字段与 API Contract 一致（Gson `@SerializedName` 对齐下划线）

- [ ] **Step 1**：写 `ModelParseTest`——一段符合 API Contract 的 JSON 字符串反序列化成 `PostDetail`，断言 `replies`/`materials` 长度与字段值正确（钉死字段名与类型）。
- [ ] **Step 2**：跑 `./gradlew testDebugUnitTest`，预期 FAIL（类不存在）。
- [ ] **Step 3**：实现上述类。
- [ ] **Step 4**：跑测试，预期 PASS；`assembleDebug` 通过。

### Task B3: 登录/注册

**Files:**
- Create: `ui/login/LoginActivity.java`、`RegisterActivity.java` + 两个 layout

**Interfaces:**
- Consumes: Task B2 的 `ApiService.register/login`、`SessionManager`。
- Produces: 登录成功 → `SessionManager.saveToken` → 跳 `MainActivity`；注册成功 → 回登录页。

- [ ] **Step 1**：写 layout（用户名/密码/昵称输入框 + 按钮）与两个 Activity 的跳转逻辑。
- [ ] **Step 2**：`assembleDebug` 通过；模拟器手测：注册 → 登录 → 进入 MainActivity；错密码弹 Toast；后端未启动时给出友好错误提示（不崩溃）。

### Task B4: 底部导航 + 首页帖子列表

**Files:**
- Create: `MainActivity.java`（BottomNavigationView 宿主）、`ui/home/HomeFragment.java`、`adapter/PostAdapter.java`、`res/menu/bottom_nav.xml`、`res/layout/fragment_home.xml`、`item_post.xml`

**Interfaces:**
- Consumes: Task B2 `getPosts`。
- Produces: 4 个 tab（首页/资料库/发帖/我的）；"发帖"点击启动 `CreatePostActivity`（Task B6），其余切 Fragment。

- [ ] **Step 1**：`bottom_nav.xml` 四项 + `MainActivity` 用 `FragmentManager` 切 Home/Materials/Profile，拦截"发帖"项跳 Activity。
- [ ] **Step 2**：`HomeFragment` 里 RecyclerView + `PostAdapter` 拉 `getPosts` 渲染（标题/摘要/作者/回复数/时间）；空列表显示占位文案。
- [ ] **Step 3**：`assembleDebug` + 手测：能看到后端已有帖子，倒序正确。

### Task B5: 帖子详情 + 回复 + 外链跳转

**Files:**
- Create: `ui/home/PostDetailActivity.java`、`adapter/ReplyAdapter.java` + `activity_post_detail.xml`、`item_reply.xml`

**Interfaces:**
- Consumes: Task B2 `getPost/reply`。
- Produces: 详情页展示正文（外链可点）、资料引用区（占位，Task B6 补数据已由后端返回）、回复列表 + 回复输入。

- [ ] **Step 1**：正文 TextView 用 `Linkify.addLinks(view, Linkify.WEB_URLS)` + 点击跳系统浏览器；正文里的裸 `http(s)://` 变可点，普通文本不受影响。
- [ ] **Step 2**：回复列表 + 底部输入框，提交调 `reply` 后刷新。
- [ ] **Step 3**：`assembleDebug` + 手测：正文外链跳浏览器、回复成功上屏。

### Task B6: 发帖 + 插入资料链接

**Files:**
- Create: `ui/home/CreatePostActivity.java` + `activity_create_post.xml`、一个资料选择器（复用 `MaterialAdapter`，可做成 Dialog/新页）

**Interfaces:**
- Consumes: Task B2 `createPost`、`getMaterials`。
- Produces: 标题+正文输入，点"插入资料"从资料库多选，提交时带 `materialIds`。

- [ ] **Step 1**：正文输入 + "插入资料"按钮 → 弹资料列表多选 → 已选资料以可删标签展示在正文下方。
- [ ] **Step 2**：提交调 `createPost(title, content, materialIds)`，成功回首页并刷新。
- [ ] **Step 3**：`assembleDebug` + 手测：发帖后帖子详情能看到挂的资料。

### Task B7: 资料库 + 上传/下载/保存/预览

**Files:**
- Create: `ui/materials/MaterialsFragment.java`、`MaterialDetailActivity.java`、`UploadMaterialActivity.java`、`adapter/MaterialAdapter.java` + 对应 layout

**Interfaces:**
- Consumes: Task B2 资料接口 + `getMyLibrary`。
- Produces:
  - 资料库 tab：顶部切换"全部/我上传的/我保存的" + 分类筛选；列表点击进详情。
  - 详情：`下载`（OkHttp 流式写 app 外部存储，完成用 `Intent.ACTION_VIEW` 调系统打开）、`保存到我的资料库`。
  - 上传页：系统文件选择器（`ACTION_GET_CONTENT`）+ 标题/分类/描述，multipart 上传。
  - 预览：图片（jpg/png/gif/webp）用 ImageView 显示；纯文本（txt/md）拉内容显示 TextView；其余走下载+系统打开。

- [ ] **Step 1**：`MaterialsFragment` + 三个视图切换 + 分类筛选 + `MaterialAdapter`。
- [ ] **Step 2**：`UploadMaterialActivity` 用 OkHttp multipart 上传。
- [ ] **Step 3**：`MaterialDetailActivity` 下载（OkHttp 流式写文件）+ `Intent.ACTION_VIEW` 打开 + 图片/文本预览分支 + 保存到资料库。
- [ ] **Step 4**：`assembleDebug` + 手测：上传一个 PDF → 出现在资料库 → 下载用系统打开；上传一张图 → 详情内预览；保存到资料库后在"我保存的"里可见。

### Task B8: 个人主页（自己 + 他人）+ 编辑资料

**Files:**
- Create: `ui/profile/ProfileFragment.java`、`UserProfileActivity.java`、`EditProfileActivity.java` + 对应 layout

**Interfaces:**
- Consumes: Task B2 `me/myLibrary/updateMe/logout/getUser/getUserPosts`。
- Produces:
  - `ProfileFragment`（"我的"）：头像昵称简介、我的帖子、我的资料库（上传+保存）、编辑资料、退出登录。
  - `UserProfileActivity`（点作者/他人进入）：昵称简介、TA 的帖子、TA 上传的资料（公开），无编辑/退出。

- [ ] **Step 1**：`ProfileFragment` 拉 `me` + `myLibrary` + 我的帖子，展示三块；退出登录清 token 回登录页。
- [ ] **Step 2**：`UserProfileActivity` 拉 `getUser(id)` + `getUserPosts(id)` 展示。
- [ ] **Step 3**：`EditProfileActivity` 改 nickname/bio/密码，调 `updateMe`。
- [ ] **Step 4**：`assembleDebug` + 手测：从帖子作者昵称点击 → 进入他人主页；编辑资料后"我的"页刷新。

---

## Phase C — 联调与演示

### Task C1: 端到端联调 + 演示脚本

**Files:**
- Create: `docs/superpowers/plans/2026-12-13-demo-script.md`（演示步骤 + 预置数据说明）

- [ ] **Step 1**：后端 `bootRun` + 两个模拟器（或一个模拟器 + 真机）连同一后端，走通完整链路：A 注册 → A 上传资料 → A 发帖并挂资料 → B 登录看帖 → B 下载/预览 → B 保存到资料库 → B 回复 → 各自看主页。
- [ ] **Step 2**：把 `BASE_URL` 切换点、10.0.2.2 vs 局域网 IP、cleartext 开关写进 demo 脚本，确保演示当天不翻车。
- [ ] **Step 3**：录一遍，列出所有手测项逐一打勾，修正发现的问题。
