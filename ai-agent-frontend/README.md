# AI Agent Frontend

基于Vue3的前端项目，提供AI恋爱大师和AI超级智能体两个聊天应用。

## 功能特性

### 主页
- 美观的卡片式应用选择界面
- 响应式设计，支持移动端

### AI 恋爱大师应用
- 聊天室风格界面
- 自动生成唯一聊天室ID
- 通过SSE实时显示AI回复
- 用户消息显示在右侧，AI消息显示在左侧

### AI 超级智能体应用
- 与恋爱大师应用相同的界面风格
- 独立的聊天会话
- SSE实时对话

## 技术栈

- **Vue 3** - 渐进式JavaScript框架
- **Vue Router 4** - 官方路由管理器
- **Axios** - HTTP客户端（项目中未使用，但已配置）
- **Vite** - 快速构建工具
- **SSE (Server-Sent Events)** - 服务器推送技术

## 项目结构

```
src/
├── components/
│   └── ChatRoom.vue          # 可复用的聊天组件
├── views/
│   ├── Home.vue             # 主页
│   ├── LoveApp.vue          # AI恋爱大师页面
│   └── ManusApp.vue         # AI超级智能体页面
├── router/
│   └── index.js             # 路由配置
├── App.vue                  # 根组件
└── main.js                  # 入口文件
```

## 后端接口

项目通过SSE连接以下后端接口：

- **AI恋爱大师**: `http://localhost:8123/api/ai/love_app/chat/sse`
  - 参数: `message` (用户消息), `chatId` (聊天室ID)

- **AI超级智能体**: `http://localhost:8123/api/ai/manus/chat`
  - 参数: `message` (用户消息)

## 安装运行

1. 安装依赖：
```bash
npm install
```

2. 启动开发服务器：
```bash
npm run dev
```

3. 访问 `http://localhost:3000`

## 构建生产版本

```bash
npm run build
```

## 注意事项

- 确保后端服务运行在 `http://localhost:8123`
- SSE连接需要浏览器支持Server-Sent Events
- 项目使用了现代ES6+语法，确保浏览器兼容性

## 开发说明

- 聊天组件 `ChatRoom.vue` 是可复用的核心组件
- SSE连接在组件卸载时会自动关闭，避免内存泄漏
- 输入框支持回车发送消息
- 消息列表会自动滚动到最新消息


