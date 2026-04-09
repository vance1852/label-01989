-- Tech Blog Schema for PostgreSQL

CREATE TABLE IF NOT EXISTS sys_user (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    nickname VARCHAR(50) NOT NULL,
    avatar VARCHAR(500) DEFAULT '',
    email VARCHAR(100) DEFAULT '',
    role INT DEFAULT 0,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS blog_category (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(200) DEFAULT '',
    sort_order INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS blog_article (
    id BIGSERIAL PRIMARY KEY,
    author_id BIGINT NOT NULL REFERENCES sys_user(id),
    category_id BIGINT NOT NULL REFERENCES blog_category(id),
    title VARCHAR(200) NOT NULL,
    summary TEXT DEFAULT '',
    content TEXT NOT NULL,
    cover_image VARCHAR(500) DEFAULT '',
    status INT DEFAULT 0,
    view_count INT DEFAULT 0,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS blog_comment (
    id BIGSERIAL PRIMARY KEY,
    article_id BIGINT NOT NULL REFERENCES blog_article(id),
    user_id BIGINT NOT NULL REFERENCES sys_user(id),
    content TEXT NOT NULL,
    status INT DEFAULT 1,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS blog_tag (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS blog_article_tag (
    id BIGSERIAL PRIMARY KEY,
    article_id BIGINT NOT NULL REFERENCES blog_article(id),
    tag_id BIGINT NOT NULL REFERENCES blog_tag(id),
    UNIQUE(article_id, tag_id)
);

CREATE TABLE IF NOT EXISTS operation_log (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT,
    action VARCHAR(100),
    target VARCHAR(200),
    ip VARCHAR(50),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX IF NOT EXISTS idx_article_author ON blog_article(author_id);
CREATE INDEX IF NOT EXISTS idx_article_category ON blog_article(category_id);
CREATE INDEX IF NOT EXISTS idx_article_status ON blog_article(status);
CREATE INDEX IF NOT EXISTS idx_comment_article ON blog_comment(article_id);
CREATE INDEX IF NOT EXISTS idx_article_tag_article ON blog_article_tag(article_id);
CREATE INDEX IF NOT EXISTS idx_article_tag_tag ON blog_article_tag(tag_id);

-- Article Favorite Table
CREATE TABLE IF NOT EXISTS blog_article_favorite (
    id BIGSERIAL PRIMARY KEY,
    article_id BIGINT NOT NULL REFERENCES blog_article(id),
    user_id BIGINT NOT NULL REFERENCES sys_user(id),
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE(article_id, user_id)
);

-- Indexes for favorite
CREATE INDEX IF NOT EXISTS idx_favorite_article ON blog_article_favorite(article_id);
CREATE INDEX IF NOT EXISTS idx_favorite_user ON blog_article_favorite(user_id);
CREATE INDEX IF NOT EXISTS idx_favorite_created ON blog_article_favorite(created_at DESC);

-- Add favorite_count to blog_article
ALTER TABLE blog_article ADD COLUMN IF NOT EXISTS favorite_count INT DEFAULT 0;

-- =============================================
-- SEED DATA
-- =============================================

-- Users (password: admin123 / user123 / dev666)
INSERT INTO sys_user (username, password, nickname, avatar, email, role) VALUES
('admin', '0192023a7bbd73250516f069df18b500', '站长小明', 'https://api.dicebear.com/7.x/avataaars/svg?seed=admin', 'admin@techblog.com', 1),
('testuser', '6ad14ba9986e3615423dfca256d04e3f', '前端小李', 'https://api.dicebear.com/7.x/avataaars/svg?seed=testuser', 'li@techblog.com', 0),
('devzhang', '0b5cab9e498e41c42e4c1ec1d5a1bdce', '后端老张', 'https://api.dicebear.com/7.x/avataaars/svg?seed=devzhang', 'zhang@techblog.com', 0)
ON CONFLICT (username) DO NOTHING;

-- Categories
INSERT INTO blog_category (name, description, sort_order) VALUES
('Java', 'Java 生态与后端开发技术', 1),
('前端开发', 'JavaScript / Vue / React 等前端技术', 2),
('Python', 'Python 编程与数据科学', 3),
('DevOps', '容器化、CI/CD 与云原生运维', 4),
('数据库', 'SQL、NoSQL 与数据库调优', 5),
('架构设计', '系统设计、微服务与分布式架构', 6)
ON CONFLICT (name) DO NOTHING;

-- Tags
INSERT INTO blog_tag (name) VALUES
('Spring Boot'), ('Vue.js'), ('Docker'), ('PostgreSQL'), ('Redis'),
('微服务'), ('前端'), ('后端'), ('Kubernetes'), ('TypeScript'),
('性能优化'), ('设计模式'), ('REST API'), ('GraphQL'), ('CI/CD')
ON CONFLICT (name) DO NOTHING;

-- =============================================
-- ARTICLES - 真实技术博客内容
-- =============================================

-- Article 1: Spring Boot (Java category, author: admin)
INSERT INTO blog_article (author_id, category_id, title, summary, content, cover_image, status, view_count, created_at) VALUES
(1, 1,
'Spring Boot 3 全新特性解析：GraalVM 原生编译与虚拟线程实战',
'Spring Boot 3 带来了对 GraalVM Native Image 的一等支持和 Java 21 虚拟线程的深度集成，本文将深入解析这些革命性特性并给出实战示例。',
'## 前言

Spring Boot 3 是 Spring 生态的一次重大升级，最低要求 Java 17，并全面拥抱 Jakarta EE 10。本文聚焦两个最具影响力的特性：GraalVM 原生编译和虚拟线程。

## 1. GraalVM Native Image 支持

Spring Boot 3 通过 Spring AOT（Ahead-of-Time）引擎，让应用可以编译为原生可执行文件：

```java
// 无需修改代码，只需添加 Maven 插件
<plugin>
    <groupId>org.graalvm.buildtools</groupId>
    <artifactId>native-maven-plugin</artifactId>
</plugin>
```

**优势对比：**

| 指标 | JVM 模式 | Native 模式 |
|------|---------|------------|
| 启动时间 | ~2.5s | ~0.05s |
| 内存占用 | ~512MB | ~80MB |
| 打包体积 | ~18MB | ~70MB |

原生编译后启动时间从秒级降到毫秒级，非常适合 Serverless 和容器化场景。

## 2. 虚拟线程（Virtual Threads）

Java 21 引入的虚拟线程让高并发编程变得简单。在 Spring Boot 3.2+ 中只需一行配置：

```yaml
spring:
  threads:
    virtual:
      enabled: true
```

这意味着每个 HTTP 请求都会运行在虚拟线程上，不再需要复杂的响应式编程模型就能处理大量并发连接。

```java
@GetMapping("/users")
public List<User> getUsers() {
    // 这个方法现在运行在虚拟线程上
    // 即使有阻塞 IO 操作也不会占用平台线程
    return userService.findAll();
}
```

## 3. 迁移指南

从 Spring Boot 2.x 迁移需要注意：
- Java 版本升级到 17+
- javax.* 包替换为 jakarta.*
- 部分废弃 API 的替代方案

## 总结

Spring Boot 3 的这些特性让 Java 在云原生时代更具竞争力。GraalVM 原生编译解决了启动慢的痛点，虚拟线程则让并发编程回归简单。建议新项目直接采用 Spring Boot 3 + Java 21 的组合。',
'https://images.unsplash.com/photo-1555066931-4365d14bab8c?w=800&h=400&fit=crop',
1, 328, NOW() - INTERVAL '1 day');

-- Article 2: Vue 3 (前端开发 category, author: testuser)
INSERT INTO blog_article (author_id, category_id, title, summary, content, cover_image, status, view_count, created_at) VALUES
(2, 2,
'Vue 3 组合式 API 最佳实践：从 Options API 到 Composition API 的优雅迁移',
'深入探讨 Vue 3 Composition API 的设计哲学，通过真实项目案例展示如何组织可复用的逻辑，以及 script setup 语法糖的高效用法。',
'## 为什么选择 Composition API

Vue 3 的组合式 API 不是为了替代选项式 API，而是为了解决大型组件中逻辑复用和代码组织的问题。

## 1. 基础对比

**Options API 的痛点：** 相关逻辑被拆散到 data、methods、computed、watch 等不同选项中。

```javascript
// Options API - 逻辑分散
export default {
  data() {
    return { count: 0, user: null }
  },
  computed: {
    doubleCount() { return this.count * 2 }
  },
  methods: {
    increment() { this.count++ }
  }
}
```

**Composition API 的优势：** 相关逻辑聚合在一起。

```vue
<script setup>
import { ref, computed } from ''vue''

// 计数器逻辑 - 内聚
const count = ref(0)
const doubleCount = computed(() => count.value * 2)
const increment = () => count.value++

// 用户逻辑 - 内聚
const user = ref(null)
const fetchUser = async (id) => {
  const res = await fetch(`/api/user/${id}`)
  user.value = await res.json()
}
</script>
```

## 2. 可复用的 Composables

将逻辑抽取为 composable 函数是 Composition API 的核心价值：

```javascript
// composables/usePagination.js
import { ref, computed } from ''vue''

export function usePagination(fetchFn, pageSize = 10) {
  const current = ref(1)
  const total = ref(0)
  const data = ref([])
  const loading = ref(false)

  const totalPages = computed(() =>
    Math.ceil(total.value / pageSize)
  )

  const loadPage = async (page) => {
    loading.value = true
    try {
      const res = await fetchFn(page, pageSize)
      data.value = res.records
      total.value = res.total
      current.value = page
    } finally {
      loading.value = false
    }
  }

  return { current, total, data, loading, totalPages, loadPage }
}
```

## 3. 与 Pinia 的配合

Pinia 天然适配 Composition API 风格：

```javascript
export const useUserStore = defineStore(''user'', () => {
  const user = ref(null)
  const isLoggedIn = computed(() => !!user.value)

  async function login(credentials) {
    const res = await api.post(''/auth/login'', credentials)
    user.value = res.data.user
  }

  return { user, isLoggedIn, login }
})
```

## 总结

Composition API 让 Vue 3 的代码组织更加灵活，配合 `<script setup>` 语法糖和 Pinia，可以构建出高度可维护的前端应用。',
'https://images.unsplash.com/photo-1627398242454-45a1465c2479?w=800&h=400&fit=crop',
1, 256, NOW() - INTERVAL '2 days');

-- Article 3: Docker (DevOps category, author: devzhang)
INSERT INTO blog_article (author_id, category_id, title, summary, content, cover_image, status, view_count, created_at) VALUES
(3, 4,
'Docker 多阶段构建实战：将 Java 应用镜像从 800MB 压缩到 80MB',
'通过多阶段构建、基础镜像选择、分层缓存等技巧，大幅减小 Docker 镜像体积，加速 CI/CD 流水线和容器启动速度。',
'## 问题背景

一个普通的 Spring Boot 应用，使用默认的 Dockerfile 构建出来的镜像往往超过 800MB。在 Kubernetes 集群中，这意味着更慢的拉取速度和更多的存储开销。

## 1. 基础版 Dockerfile（反面教材）

```dockerfile
# 不推荐：镜像体积 ~800MB
FROM maven:3.9-eclipse-temurin-17
WORKDIR /app
COPY . .
RUN mvn package -DskipTests
CMD ["java", "-jar", "target/app.jar"]
```

问题：Maven、源码、编译中间产物全部打包进了最终镜像。

## 2. 多阶段构建（推荐方案）

```dockerfile
# 阶段一：编译
FROM maven:3.9-eclipse-temurin-17 AS build
WORKDIR /app
COPY pom.xml .
RUN mvn dependency:go-offline -B
COPY src ./src
RUN mvn package -DskipTests -B

# 阶段二：运行（仅包含 JRE + JAR）
FROM eclipse-temurin:17-jre-alpine
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**体积对比：**
- 基础版：~800MB
- 多阶段 + JRE：~280MB
- 多阶段 + JRE Alpine：~180MB
- 多阶段 + jlink 自定义 JRE：~80MB

## 3. 利用 Docker 层缓存

关键技巧：先复制 `pom.xml` 并下载依赖，再复制源码。这样只要依赖不变，就能命中缓存。

```dockerfile
COPY pom.xml .
RUN mvn dependency:go-offline -B  # 这一层会被缓存
COPY src ./src                     # 源码变化不影响上面的缓存
RUN mvn package -DskipTests -B
```

## 4. 使用 jlink 构建最小 JRE

```dockerfile
FROM eclipse-temurin:17-jdk-alpine AS jre-build
RUN jlink --add-modules java.base,java.logging,java.sql,java.naming,java.management,java.instrument,java.desktop,java.security.jgss,jdk.unsupported \
    --strip-debug --no-man-pages --no-header-files \
    --compress=2 --output /custom-jre

FROM alpine:3.19
COPY --from=jre-build /custom-jre /opt/java
COPY --from=build /app/target/*.jar /app/app.jar
ENV PATH="/opt/java/bin:$PATH"
ENTRYPOINT ["java", "-jar", "/app/app.jar"]
```

## 总结

多阶段构建是容器化 Java 应用的必备技能。配合 Alpine 基础镜像和 jlink，可以将镜像体积压缩 90% 以上，显著提升部署效率。',
'https://images.unsplash.com/photo-1605745341112-85968b19335b?w=800&h=400&fit=crop',
1, 412, NOW() - INTERVAL '3 days');

-- Article 4: PostgreSQL (数据库 category, author: devzhang)
INSERT INTO blog_article (author_id, category_id, title, summary, content, cover_image, status, view_count, created_at) VALUES
(3, 5,
'PostgreSQL 性能调优指南：从慢查询分析到索引优化',
'系统性地介绍 PostgreSQL 性能调优方法论，包括 EXPLAIN 分析、索引策略、连接池配置和查询重写技巧，附带真实案例。',
'## 前言

PostgreSQL 是功能最强大的开源关系型数据库，但默认配置往往不适合生产环境。本文分享一套实用的调优方法论。

## 1. EXPLAIN ANALYZE 是你的好朋友

```sql
EXPLAIN (ANALYZE, BUFFERS, FORMAT TEXT)
SELECT a.*, u.nickname
FROM blog_article a
JOIN sys_user u ON a.author_id = u.id
WHERE a.status = 1
ORDER BY a.created_at DESC
LIMIT 20;
```

关注以下指标：
- **Seq Scan**：全表扫描，数据量大时需要加索引
- **Nested Loop**：小表关联时正常，大表关联需警惕
- **Sort**：如果 Sort Method 显示 external merge，说明内存不足

## 2. 索引策略

```sql
-- 复合索引：覆盖常用查询条件
CREATE INDEX idx_article_status_created
ON blog_article(status, created_at DESC);

-- 部分索引：只索引有意义的数据
CREATE INDEX idx_article_published
ON blog_article(created_at DESC)
WHERE status = 1;

-- GIN 索引：全文搜索
CREATE INDEX idx_article_content_search
ON blog_article USING GIN(to_tsvector(''chinese'', title || '' '' || content));
```

## 3. 关键配置参数

```ini
# postgresql.conf 生产环境推荐
shared_buffers = 4GB          # 总内存的 25%
effective_cache_size = 12GB   # 总内存的 75%
work_mem = 64MB               # 复杂排序/哈希操作
maintenance_work_mem = 1GB    # VACUUM/CREATE INDEX
random_page_cost = 1.1        # SSD 存储
effective_io_concurrency = 200 # SSD 存储

# WAL 相关
wal_buffers = 64MB
checkpoint_completion_target = 0.9
max_wal_size = 4GB
```

## 4. 连接池配置

不要让应用直连数据库，使用 PgBouncer 或 HikariCP：

```yaml
# HikariCP 推荐配置
spring:
  datasource:
    hikari:
      maximum-pool-size: 20
      minimum-idle: 5
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
```

连接数公式：`connections = (core_count * 2) + effective_spindle_count`

## 5. 慢查询日志

```ini
log_min_duration_statement = 200  # 记录超过 200ms 的查询
log_statement = ''none''
log_lock_waits = on
```

## 总结

PostgreSQL 调优是一个系统工程，核心思路是：先用 EXPLAIN 定位问题，再通过索引和配置优化解决。记住，过早优化是万恶之源，先确保有性能问题再动手。',
'https://images.unsplash.com/photo-1544383835-bda2bc66a55d?w=800&h=400&fit=crop',
1, 189, NOW() - INTERVAL '4 days');

-- Article 5: 微服务架构 (架构设计 category, author: admin)
INSERT INTO blog_article (author_id, category_id, title, summary, content, cover_image, status, view_count, created_at) VALUES
(1, 6,
'微服务架构落地实践：从单体到微服务的渐进式拆分策略',
'分享从单体应用向微服务架构演进的实战经验，包括服务拆分原则、通信方式选择、数据一致性方案和常见陷阱。',
'## 什么时候该拆微服务

**不要为了微服务而微服务。** 如果你的团队少于 10 人，单体应用可能是更好的选择。微服务解决的是组织扩展性问题，而不是技术问题。

拆分信号：
- 不同模块的发布节奏差异大
- 团队规模增长导致代码冲突频繁
- 某个模块需要独立扩缩容

## 1. 拆分原则

**按业务领域拆分，而非技术层拆分。**

```
❌ 错误：按技术层拆分
├── user-api-service
├── user-dao-service
└── user-cache-service

✅ 正确：按业务域拆分
├── user-service        (用户注册/登录/资料)
├── article-service     (文章 CRUD/搜索)
├── comment-service     (评论/通知)
└── analytics-service   (数据统计/报表)
```

## 2. 服务间通信

| 方式 | 适用场景 | 示例 |
|------|---------|------|
| REST/HTTP | 同步查询 | 获取用户信息 |
| gRPC | 高性能内部调用 | 实时推荐计算 |
| 消息队列 | 异步事件 | 发布文章后通知 |

推荐组合：对外 REST，内部 gRPC，异步用 Kafka/RabbitMQ。

## 3. 数据一致性

微服务最大的挑战是分布式数据一致性。

**Saga 模式示例（创建订单）：**

```
1. 订单服务：创建订单（PENDING）
2. 库存服务：扣减库存
   - 成功 → 3
   - 失败 → 补偿：取消订单
3. 支付服务：扣款
   - 成功 → 4
   - 失败 → 补偿：恢复库存 → 取消订单
4. 订单服务：更新状态（CONFIRMED）
```

## 4. 常见陷阱

- **分布式单体**：服务拆了但强耦合，改一个要改一片
- **过度拆分**：10 个人维护 50 个服务
- **忽略运维成本**：没有完善的监控、链路追踪就上微服务
- **共享数据库**：多个服务读写同一张表

## 5. 基础设施要求

上微服务前，确保你有：
- 容器编排（Kubernetes）
- 服务注册发现（Nacos / Consul）
- 配置中心
- 链路追踪（Jaeger / SkyWalking）
- 日志聚合（ELK / Loki）
- CI/CD 流水线

## 总结

微服务不是银弹。渐进式拆分、先做好基础设施、按业务域划分边界，是成功落地微服务的关键。',
'https://images.unsplash.com/photo-1558494949-ef010cbdcc31?w=800&h=400&fit=crop',
1, 567, NOW() - INTERVAL '5 days');

-- Article 6: Python (Python category, author: testuser)
INSERT INTO blog_article (author_id, category_id, title, summary, content, cover_image, status, view_count, created_at) VALUES
(2, 3,
'Python 异步编程深度指南：asyncio 从入门到生产实践',
'全面解析 Python asyncio 的工作原理，对比多线程与协程的性能差异，并给出 Web 爬虫和 API 服务的异步化实战方案。',
'## 为什么需要异步

Python 的 GIL 限制了多线程在 CPU 密集型任务中的表现，但对于 IO 密集型任务（网络请求、数据库查询），asyncio 可以带来数量级的性能提升。

## 1. 基础概念

```python
import asyncio
import aiohttp

async def fetch_url(session, url):
    """协程函数：非阻塞地获取 URL 内容"""
    async with session.get(url) as response:
        return await response.text()

async def main():
    urls = [
        "https://api.github.com",
        "https://httpbin.org/get",
        "https://jsonplaceholder.typicode.com/posts/1",
    ]

    async with aiohttp.ClientSession() as session:
        # 并发执行所有请求
        tasks = [fetch_url(session, url) for url in urls]
        results = await asyncio.gather(*tasks)

    for url, result in zip(urls, results):
        print(f"{url}: {len(result)} bytes")

asyncio.run(main())
```

## 2. 性能对比

测试场景：并发请求 100 个 URL

| 方式 | 耗时 | 内存 |
|------|------|------|
| 同步 requests | ~45s | ~50MB |
| 多线程 (20线程) | ~5s | ~80MB |
| asyncio + aiohttp | ~1.2s | ~35MB |

## 3. 生产级异步 Web 服务

```python
from fastapi import FastAPI
from contextlib import asynccontextmanager
import asyncpg

@asynccontextmanager
async def lifespan(app: FastAPI):
    # 启动时创建连接池
    app.state.pool = await asyncpg.create_pool(
        "postgresql://postgres:password@localhost/mydb",
        min_size=5, max_size=20
    )
    yield
    await app.state.pool.close()

app = FastAPI(lifespan=lifespan)

@app.get("/articles")
async def get_articles():
    async with app.state.pool.acquire() as conn:
        rows = await conn.fetch(
            "SELECT * FROM blog_article WHERE status = 1 ORDER BY created_at DESC LIMIT 20"
        )
        return [dict(row) for row in rows]
```

## 4. 常见陷阱

- **不要在协程中调用阻塞函数**：用 `asyncio.to_thread()` 包装
- **注意异常处理**：`gather()` 默认一个失败全部失败，用 `return_exceptions=True`
- **连接池很重要**：不要每次请求都创建新连接

## 总结

asyncio 是 Python 处理高并发 IO 的利器。配合 aiohttp、asyncpg、FastAPI 等异步库，可以构建出高性能的 Python 后端服务。',
'https://images.unsplash.com/photo-1526379095098-d400fd0bf935?w=800&h=400&fit=crop',
1, 203, NOW() - INTERVAL '6 days');

-- Article 7: TypeScript (前端开发 category, author: testuser)
INSERT INTO blog_article (author_id, category_id, title, summary, content, cover_image, status, view_count, created_at) VALUES
(2, 2,
'TypeScript 5.x 高级类型体操：用类型系统构建安全的 API 层',
'探索 TypeScript 高级类型特性，包括条件类型、模板字面量类型和 infer 关键字，实战构建类型安全的 Axios 请求封装。',
'## 类型安全的价值

在大型前端项目中，API 调用是 bug 的高发区。通过 TypeScript 的高级类型，我们可以在编译期就捕获大部分错误。

## 1. 基础：泛型约束

```typescript
// 定义 API 响应的通用结构
interface ApiResponse<T> {
  code: number
  message: string
  data: T
}

// 类型安全的请求函数
async function request<T>(url: string, options?: RequestInit): Promise<T> {
  const res = await fetch(url, options)
  const json: ApiResponse<T> = await res.json()
  if (json.code !== 200) throw new Error(json.message)
  return json.data
}

// 使用时自动推断返回类型
interface User { id: number; name: string; email: string }
const user = await request<User>(''/api/user/1'')
// user 的类型是 User，IDE 自动补全 user.id, user.name, user.email
```

## 2. 条件类型 + infer

```typescript
// 从函数类型中提取返回值类型
type ReturnOf<T> = T extends (...args: any[]) => infer R ? R : never

// 从 Promise 中提取内部类型
type Unwrap<T> = T extends Promise<infer U> ? U : T

// 实际应用：自动推断 API 返回类型
type UserListResult = Unwrap<ReturnType<typeof getUserList>>
```

## 3. 模板字面量类型

```typescript
// 自动生成 RESTful 路由类型
type Method = ''GET'' | ''POST'' | ''PUT'' | ''DELETE''
type Resource = ''user'' | ''article'' | ''comment''
type ApiRoute = `${Lowercase<Method>} /api/${Resource}`
// 结果："get /api/user" | "get /api/article" | ... (12种组合)

// 事件名称类型
type EventName<T extends string> = `on${Capitalize<T>}`
type ClickEvent = EventName<''click''>  // "onClick"
```

## 4. 实战：类型安全的 API 定义

```typescript
// 定义 API 契约
interface ApiMap {
  ''GET /api/article/list'': {
    params: { page: number; size: number; categoryId?: number }
    response: { records: Article[]; total: number }
  }
  ''POST /api/auth/login'': {
    params: { username: string; password: string }
    response: { token: string; user: User }
  }
}

// 类型安全的请求函数
function api<K extends keyof ApiMap>(
  key: K,
  params: ApiMap[K][''params'']
): Promise<ApiMap[K][''response'']> {
  const [method, url] = key.split('' '')
  // ... 实际请求逻辑
}

// 使用：参数和返回值都有完整类型提示
const result = await api(''GET /api/article/list'', { page: 1, size: 10 })
// result.records 自动推断为 Article[]
```

## 总结

TypeScript 的类型系统远比大多数人想象的强大。善用泛型、条件类型和模板字面量，可以在编译期消除大量运行时错误，让重构变得安全可靠。',
'https://images.unsplash.com/photo-1516116216624-53e697fedbea?w=800&h=400&fit=crop',
1, 178, NOW() - INTERVAL '7 days');

-- Article 8: Redis (数据库 category, author: admin)
INSERT INTO blog_article (author_id, category_id, title, summary, content, cover_image, status, view_count, created_at) VALUES
(1, 5,
'Redis 缓存设计模式：穿透、击穿、雪崩的工程化解决方案',
'深入分析 Redis 缓存的三大经典问题，给出生产环境中经过验证的解决方案，包括布隆过滤器、互斥锁和多级缓存架构。',
'## 缓存的本质

缓存是用空间换时间的策略。但引入缓存后，数据一致性和可用性问题随之而来。

## 1. 缓存穿透

**问题：** 查询一个不存在的数据，缓存未命中，每次都打到数据库。

**方案一：缓存空值**
```java
public User getUser(Long id) {
    String key = "user:" + id;
    String cached = redis.get(key);

    if (cached != null) {
        return "NULL".equals(cached) ? null : JSON.parseObject(cached, User.class);
    }

    User user = userMapper.selectById(id);
    if (user != null) {
        redis.setex(key, 3600, JSON.toJSONString(user));
    } else {
        // 缓存空值，短过期时间
        redis.setex(key, 300, "NULL");
    }
    return user;
}
```

**方案二：布隆过滤器**
```java
// 启动时加载所有存在的 ID 到布隆过滤器
BloomFilter<Long> bloomFilter = BloomFilter.create(
    Funnels.longFunnel(), 1000000, 0.01);

public User getUser(Long id) {
    // 布隆过滤器判断：不存在则一定不存在
    if (!bloomFilter.mightContain(id)) {
        return null;
    }
    // 正常缓存逻辑...
}
```

## 2. 缓存击穿

**问题：** 热点 key 过期瞬间，大量并发请求同时打到数据库。

**方案：互斥锁**
```java
public User getHotUser(Long id) {
    String key = "user:" + id;
    String cached = redis.get(key);
    if (cached != null) return JSON.parseObject(cached, User.class);

    // 获取分布式锁
    String lockKey = "lock:user:" + id;
    if (redis.setnx(lockKey, "1", 10)) {
        try {
            User user = userMapper.selectById(id);
            redis.setex(key, 3600, JSON.toJSONString(user));
            return user;
        } finally {
            redis.del(lockKey);
        }
    } else {
        // 未获取到锁，短暂等待后重试
        Thread.sleep(50);
        return getHotUser(id);
    }
}
```

## 3. 缓存雪崩

**问题：** 大量 key 同时过期，或 Redis 宕机，请求全部打到数据库。

**方案：**
- 过期时间加随机值：`expire = baseTime + random(0, 300)`
- 多级缓存：本地缓存（Caffeine）→ Redis → 数据库
- 熔断降级：Sentinel / Resilience4j

```java
// 多级缓存示例
@Cacheable(cacheNames = "users", key = "#id")  // L1: Caffeine
public User getUser(Long id) {
    String cached = redis.get("user:" + id);    // L2: Redis
    if (cached != null) return JSON.parseObject(cached, User.class);

    User user = userMapper.selectById(id);       // L3: Database
    redis.setex("user:" + id, 3600 + ThreadLocalRandom.current().nextInt(300),
                JSON.toJSONString(user));
    return user;
}
```

## 总结

缓存问题的核心是：用合理的策略保护数据库。穿透用布隆过滤器，击穿用互斥锁，雪崩用多级缓存 + 随机过期。没有银弹，根据业务场景选择合适的方案。',
'https://images.unsplash.com/photo-1558494949-ef010cbdcc31?w=800&h=400&fit=crop',
1, 445, NOW() - INTERVAL '8 days');

-- =============================================
-- ARTICLE-TAG RELATIONS
-- =============================================
INSERT INTO blog_article_tag (article_id, tag_id) VALUES
(1, 1), (1, 8),           -- Spring Boot: Spring Boot, 后端
(2, 2), (2, 7), (2, 10),  -- Vue 3: Vue.js, 前端, TypeScript
(3, 3), (3, 9), (3, 15),  -- Docker: Docker, Kubernetes, CI/CD
(4, 4), (4, 11),          -- PostgreSQL: PostgreSQL, 性能优化
(5, 6), (5, 12), (5, 9),  -- 微服务: 微服务, 设计模式, Kubernetes
(6, 8), (6, 11),          -- Python: 后端, 性能优化
(7, 10), (7, 7), (7, 13), -- TypeScript: TypeScript, 前端, REST API
(8, 5), (8, 11), (8, 12); -- Redis: Redis, 性能优化, 设计模式

-- =============================================
-- COMMENTS - 真实评论
-- =============================================
INSERT INTO blog_comment (article_id, user_id, content, status, created_at) VALUES
(1, 2, '虚拟线程确实是 Java 21 最让人兴奋的特性，我们团队已经在新项目中用上了，配合 Spring Boot 3.2 体验很好。', 1, NOW() - INTERVAL '12 hours'),
(1, 3, '请问 GraalVM 原生编译对反射的支持怎么样？Spring 生态中大量使用反射，会不会有兼容性问题？', 1, NOW() - INTERVAL '6 hours'),
(2, 1, 'Composition API 配合 script setup 写起来确实舒服，但团队里有些同学还是习惯 Options API，过渡期怎么处理比较好？', 1, NOW() - INTERVAL '1 day'),
(2, 3, 'usePagination 这个 composable 封装得很实用，我在项目里也是类似的思路，建议再加一个 useDebounce 配合搜索使用。', 1, NOW() - INTERVAL '18 hours'),
(3, 1, '多阶段构建是必须的，我们之前镜像 1.2GB，优化后降到 90MB，CI/CD 速度提升了好几倍。', 1, NOW() - INTERVAL '2 days'),
(3, 2, 'jlink 自定义 JRE 这个方案不错，不过需要注意模块依赖分析，漏掉模块会导致运行时 ClassNotFoundException。', 1, NOW() - INTERVAL '1 day'),
(4, 1, '部分索引这个技巧很实用，我们有张表 90% 的查询都是 status=1，加了部分索引后查询速度提升了 3 倍。', 1, NOW() - INTERVAL '3 days'),
(5, 2, '非常认同"不要为了微服务而微服务"这个观点。我们之前 5 个人的团队硬上微服务，结果运维成本比开发成本还高。', 1, NOW() - INTERVAL '4 days'),
(5, 3, 'Saga 模式在实际落地中还是挺复杂的，推荐看看 Seata 框架，对 Spring Cloud 生态支持比较好。', 1, NOW() - INTERVAL '3 days'),
(6, 1, 'asyncio 的性能确实惊人，但调试起来比同步代码难不少。推荐用 aiodebug 库来检测协程泄漏。', 1, NOW() - INTERVAL '5 days'),
(7, 3, '模板字面量类型太强了，我用它实现了路由参数的自动类型推断，再也不用手动写类型了。', 1, NOW() - INTERVAL '6 days'),
(8, 2, '布隆过滤器 + 互斥锁的组合在我们的电商项目中用了两年了，非常稳定。补充一点：Redisson 的 RBloomFilter 用起来更方便。', 1, NOW() - INTERVAL '7 days');
