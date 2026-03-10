# AI Code For Ruoyi

基于ruoyi架构集成建大的ai对话和代码生成功能模块，使用 Spring2.5 + Vue2 + MyBatisPlus。

## 功能特性

- **智能对话**：与 AI 进行自然语言交互，生成代码
- **代码生成**：支持 CRUD 接口、实体类、Service 等代码自动生成
- **代码分析**：检测代码潜在缺陷并提供修复建议
- **代码优化**：优化代码性能和可读性
- **会话管理**：支持多会话管理，保存对话历史
- **一键应用**：生成的代码可直接应用到指定文件

## 技术栈

- **后端**：Spring Boot 2.5、MyBatis、MySQL
- **前端**：Vue2、Element UI
- **AI 模型**：支持 Ollama 本地模型 / OpenAI 兼容 API

## 快速开始

### 1. 数据库配置

执行 `sql/ai_code_generation.sql` 创建数据表和菜单权限：

```bash
mysql -u root -p your_database < sql/ai_code_generation.sql
```

### 2. AI 配置

在 `application.yml` 中配置 AI 参数：

```yaml
# AI 代码生成配置
ai:
  enabled: true
  model:
    name: qwen2.5:7b          # 模型名称
    api-key:                  # API Key（Ollama 可留空）
    api-url: http://localhost:11434/   # API 地址
    timeout: 300000           # 超时时间（毫秒）
```

### 3. 构建运行


## 模块结构

```
├── ruoyi-admin/          # 管理后台模块
├── ruoyi-ai/             # AI 代码生成模块
│   ├── controller/       # 控制器
│   ├── service/          # 服务层
│   ├── domain/           # 实体类
│   └── mapper/           # 数据访问层
├── ruoyi-common/         # 通用工具模块
├── ruoyi-system/         # 系统模块
├── ruiyi-ui/             # 前端项目
└── sql/                  # 数据库脚本
```

## API 接口

| 接口 | 方法 | 说明 |
|------|------|------|
| `/ai/code/chat` | POST | AI 对话生成代码 |
| `/ai/code/analyze` | POST | 代码缺陷分析 |
| `/ai/code/optimize` | POST | 代码优化 |
| `/ai/code/apply` | POST | 应用代码到文件 |
| `/ai/code/session/my` | GET | 获取我的会话列表 |
| `/ai/code/session/{id}` | GET | 获取会话详情 |

## 支持的 AI 模型

- **Ollama 本地模型**：qwen2.5、llama3、deepseek 等
- **OpenAI 兼容 API**：OpenAI、通义千问、智谱 AI 等