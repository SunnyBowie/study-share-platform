# Postman 测试操作文档（详细版）

这份文档手把手教你用 Postman 测试后端的每一个接口。**完全照着步骤点就行**，每一步都写了：点哪里、改什么、期望看到什么。

---

## 0. 开始前的两件事

### 0.1 确保后端在运行

后端不启动，Postman 一个接口都测不了。启动方法：

1. 打开一个终端（PowerShell 或 Git Bash），进入 `backend/` 目录。
2. 运行：
   - PowerShell：`.\gradlew.bat bootRun`
   - Git Bash：`./gradlew bootRun`
3. 看到 `Started ShareApplication` 就是启动成功了，监听 8080 端口。

验证（可选）：浏览器打开 `http://localhost:8080/api/health`，能看到 `{"status":"ok"}` 就说明后端好了。

### 0.2 导入测试集合

我已经把 14 个接口打包成了一个 Postman 集合文件：`docs/postman-collection.json`。

1. 打开 Postman。
2. 点左上角 **Import**（导入）按钮。
3. 选 **Upload Files**，选中 `docs/postman-collection.json`，点打开。
4. 左侧会多出一个集合「**学习资料分享平台 API**」，点开能看到 3 个分组：认证、帖子、资料。

---

## 1. 集合里的变量说明

先点一下集合名「学习资料分享平台 API」，右侧会看到几个标签页，点 **Variables（变量）**：

| 变量名 | 默认值 | 用途 |
|---|---|---|
| `baseUrl` | `http://localhost:8080` | 后端地址，一般不用改 |
| `token` | （空） | 登录后填这里，之后带锁的接口自动用它 |

**整个测试最关键的一步就是：登录后把 token 填到这个 `token` 变量里。**（见第 3 步）

---

## 2. 正式开始：按顺序测

> 下面所有接口里出现的 `{{baseUrl}}` 会自动替换成 `http://localhost:8080`，你不用管。
>
> 带「🔒 需登录」的接口，必须先做完第 2、3 步（登录 + 填 token）才能测。

### 第 1 步：注册

1. 展开左侧「认证」分组 → 点 **注册**。
2. 中间会看到请求配置。确认：
   - 方法：`POST`
   - URL：`{{baseUrl}}/api/register`
   - 点 **Body** 标签 → 选 **raw** → 右侧下拉选 **JSON**。
3. 请求体（可以改成你自己的用户名）：
   ```json
   {
     "username": "alice",
     "password": "123456",
     "nickname": "小明"
   }
   ```
4. 点 **Send**。
5. **期望**：右下角状态码 `201 Created`，返回：
   ```json
   {
     "id": 1,
     "username": "alice",
     "nickname": "小明",
     "bio": ""
   }
   ```
   - 看到 `201` 和 `id` 就说明注册成功。
   - 如果返回 `409` 和 `{"error":"用户名已存在"}`，说明这个用户名注册过了，换个 username 再发一次。

### 第 2 步：登录（拿 token）

1. 点「认证」分组下的 **登录**。
2. 确认方法 `POST`、URL `{{baseUrl}}/api/login`，Body 是 raw + JSON。
3. 请求体（用户名密码跟第 1 步保持一致）：
   ```json
   {
     "username": "alice",
     "password": "123456"
   }
   ```
4. 点 **Send**。
5. **期望**：状态码 `200 OK`，返回类似：
   ```json
   {
     "token": "e87399ae-79bc-440f-8f09-438a96ecc55e",
     "user": {
       "id": 1,
       "username": "alice",
       "nickname": "小明",
       "bio": ""
     }
   }
   ```
   - **把 `token` 后面那串字母数字复制下来**（只复制引号里面的值，不含引号）。

### 第 3 步：把 token 填进变量（关键！）

1. 点集合名「学习资料分享平台 API」。
2. 右侧点 **Variables（变量）** 标签。
3. 找到 `token` 那一行，在 **Current Value（当前值）** 里粘贴刚复制的 token。
4. 点右上角 **Save**（保存）。
5. 这样后面所有带 🔒 的接口会自动带上 `Authorization: Bearer <你的token>`。

> 验证是否配好：直接跳到第 4 步「我的信息」，如果返回 200 而不是 401，就说明 token 配对了。

### 第 4 步：我的信息（验证登录态）

1. 点「认证」→ **我的信息 (需登录)**。
2. 直接点 **Send**（不用改任何东西）。
3. **期望**：`200 OK`：
   ```json
   {
     "id": 1,
     "username": "alice",
     "nickname": "小明",
     "bio": "",
     "materialCount": 0,
     "postCount": 0
   }
   ```
   - `materialCount` / `postCount` 是你上传的资料数 / 发的帖子数，现在是 0，后面会变。
   - 如果返回 `401`，说明 token 没填对，回到第 3 步检查。

### 第 5 步：发帖

1. 点「帖子」分组 → **发帖 (需登录)**。
2. Body（raw + JSON）：
   ```json
   {
     "title": "求高数期末真题",
     "content": "如题，谢谢！"
   }
   ```
3. 点 **Send**。
4. **期望**：`201 Created`，返回里有一个 `id`（比如 `1`）。**记住这个 id**，第 6、7 步要用。
   - 返回类似：`{"id":1,"title":"求高数期末真题","content":"如题，谢谢！","authorId":1,"authorName":"小明","replyCount":0,"materialCount":0,"createdAt":"..."}`

### 第 6 步：帖子列表

1. 点「帖子」→ **帖子列表**。
2. 直接 **Send**（GET 请求，没有 Body）。
3. **期望**：`200 OK`，返回一个数组，里面能看到你刚发的帖子（时间倒序，最新的在最前）。

### 第 7 步：回复帖子

1. 点「帖子」→ **回复（把 1 换成帖子 id，需登录）**。
2. 先把 URL 里的 `/posts/1/replies` 的 `1` 换成你第 5 步拿到的帖子 id。
   - 改 URL：直接在请求顶部的 URL 输入框里改。
3. Body（raw + JSON）：
   ```json
   {
     "content": "我有，私聊发你"
   }
   ```
4. 点 **Send**。
5. **期望**：`201 Created`，返回回复对象（含 `authorName` 等）。

### 第 8 步：帖子详情（看回复和资料链接）

1. 点「帖子」→ **帖子详情（把 1 换成帖子 id）**。
2. 把 URL 的 `1` 换成你的帖子 id。
3. 点 **Send**。
4. **期望**：`200 OK`，返回帖子的完整信息，其中：
   - `"replies"`：数组，里面有第 7 步发的回复。
   - `"materials"`：数组，现在应该是空的 `[]`（还没挂资料）。

### 第 9 步：上传资料（注意：是 form-data，不是 JSON）

1. 点「资料」分组 → **上传资料 (需登录, form-data)**。
2. 点 **Body** 标签 → 选 **form-data**。
3. 表格里有 4 个 key，`file` 那行：
   - 把鼠标移到 `file` 这行的右边，会出现一个下拉框（Text / File），改成 **File**。
   - 然后点 **Select Files**，随便选一个本地文件（比如一个 PDF 或图片）。
4. 其余三行保持默认，或改一下：
   - `title`：高数期末复习资料
   - `category`：高数
5. **注意**：这个接口不要手动加 `Content-Type` 头（form-data 会自动带 boundary）。集合里已经只配了 Authorization 头，你不用动。
6. 点 **Send**。
7. **期望**：`201 Created`，返回资料对象，**记住里面的 `id`**（第 11 步用）。
   - 返回类似：`{"id":1,"ownerId":1,"ownerName":"小明","title":"高数期末复习资料","originalName":"xxx.pdf","size":12345,...}`

### 第 10 步：资料列表（按分类筛选）

1. 点「资料」→ **资料列表（可按分类）**。
2. URL 默认是 `{{baseUrl}}/api/materials?category=高数`。
   - 想看全部：把 `?category=高数` 删掉。
3. 点 **Send**。
4. **期望**：`200 OK`，数组，里面有你刚上传的资料。

### 第 11 步：保存到我的资料库

1. 点「资料」→ **保存到资料库（把 1 换成资料 id，需登录）**。
2. URL 里的 `1` 换成第 9 步的资料 id。
3. 点 **Send**。
4. **期望**：`200 OK`，返回 `{"status":"ok"}`。

### 第 12 步：我的资料库

1. 点「资料」→ **我的资料库 (需登录)**。
2. 直接 **Send**。
3. **期望**：`200 OK`，数组里既有你上传的、也有你保存的资料（第 9 步上传的资料应该在里面）。

### 第 13 步：修改资料 / 改密码（可选）

1. 点「认证」→ **修改资料 (需登录)**。
2. Body（raw + JSON）：
   ```json
   {
     "nickname": "小明同学",
     "bio": "大三，计算机专业"
   }
   ```
3. **Send** → 期望 `200 OK`，nickname 变成「小明同学」。
4. 想改密码，把 Body 换成：
   ```json
   {
     "password": "newpass123"
   }
   ```
   - 改完密码后，旧密码登录会 401，新密码登录才 200。

### 第 14 步：退出登录（可选）

1. 点「认证」→ **退出登录 (需登录)**。
2. 点 **Send** → 期望 `200 OK`，返回 `{"status":"ok"}`。
3. 退出后那个 token 就失效了，再调带锁接口会 401。

---

## 3. 完整接口速查表

| # | 方法 | 路径 | 需登录 | 成功状态 | 说明 |
|---|---|---|---|---|---|
| 1 | POST | `/api/register` | 否 | 201 | 注册，body: username/password/nickname |
| 2 | POST | `/api/login` | 否 | 200 | 登录，返回 token |
| 3 | POST | `/api/logout` | 是 | 200 | 退出 |
| 4 | GET | `/api/user/me` | 是 | 200 | 我的信息（含 materialCount/postCount） |
| 5 | PUT | `/api/user/me` | 是 | 200 | 改昵称/简介/密码 |
| 6 | GET | `/api/user/{id}` | 否 | 200 | 某用户信息 |
| 7 | GET | `/api/users/{id}/posts` | 否 | 200 | 某用户发的帖子 |
| 8 | POST | `/api/posts` | 是 | 201 | 发帖，body: title/content/materialIds |
| 9 | GET | `/api/posts` | 否 | 200 | 帖子列表（倒序） |
| 10 | GET | `/api/posts/{id}` | 否 | 200 | 帖子详情（含 replies/materials） |
| 11 | POST | `/api/posts/{id}/replies` | 是 | 201 | 回复，body: content |
| 12 | POST | `/api/materials/upload` | 是 | 201 | 上传资料（form-data） |
| 13 | GET | `/api/materials` | 否 | 200 | 资料列表，可 `?category=` 筛选 |
| 14 | GET | `/api/materials/{id}` | 否 | 200 | 资料详情 |
| 15 | GET | `/api/materials/{id}/download` | 否 | 200 | 下载文件 |
| 16 | POST | `/api/materials/{id}/save` | 是 | 200 | 保存到资料库 |
| 17 | DELETE | `/api/materials/{id}/save` | 是 | 200 | 取消保存 |
| 18 | GET | `/api/user/me/library` | 是 | 200 | 我的资料库（上传+保存） |

## 4. 常见错误对照表

| 状态码 | 返回 | 含义 | 怎么解决 |
|---|---|---|---|
| 400 | `{"error":"Bad Request"}` | 请求体格式不对 | 检查 Body 是不是 raw+JSON；中文若用 curl 发可能乱码，用 Postman 的 App 测没问题 |
| 401 | `{"error":"用户名或密码错误"}` | 登录密码错 | 核对密码 |
| 401 | `{"error":"未登录或 token 无效"}` | 带锁接口没带对的 token | 重新登录，把新 token 填进集合变量 |
| 404 | `{"error":"资料不存在"}` / `{"error":"帖子不存在"}` | id 不存在 | 检查 URL 里的 id 对不对 |
| 409 | `{"error":"用户名已存在"}` | 注册重名 | 换个 username |
| 连接失败（转圈后报错） | — | 后端没启动 | 回第 0.1 节启动后端 |
