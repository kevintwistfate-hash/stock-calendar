# 股票日历备忘录

前后端分离的股票买入/卖出备忘记录系统，按月日历视图展示，支持 PC 与移动端。

## 技术栈

- **后端**：Spring Boot 2.7 + Spring Data JPA + H2（文件模式）+ Java 8
- **前端**：Vue 2.7 + Vue CLI 5 + Element UI + Axios
- **部署**：阿里云 ECS + Nginx 反代

## 功能

1. **日历展示**：按月份 6×7 网格展示，工具栏快速切换上一月/下一月/上一年/下一年/今天
2. **股票备忘 CRUD**：在任意日期上新增/编辑/删除买入或卖出记录，含股票代码、名称、操作类型、数量、价格、备注
3. **当日记录展示**：日格内直接展示当日所有备忘，前 5 条直接可见，超过部分纵向滚动查看；点击日期数字弹窗带操作的完整列表
4. **响应式适配**：同一套页面同时适配 PC（≥768px）与移动端（<768px）

## 本地开发

### 启动后端

```bash
cd backend
mvn spring-boot:run
# http://localhost:8081
# H2 控制台: http://localhost:8081/h2-console  JDBC URL: jdbc:h2:file:./data/stockdb
```

### 启动前端

```bash
cd frontend
npm install
npm run serve
# http://localhost:8080
```

前端通过 `vue.config.js` 中的 `/api` 代理转发到后端 8081。

## 接口

| 方法 | 路径 | 说明 |
|---|---|---|
| GET | `/api/memos?year=&month=` | 按月查询 |
| GET | `/api/memos/by-date?date=YYYY-MM-DD` | 按日查询 |
| POST | `/api/memos` | 新增 |
| PUT | `/api/memos/{id}` | 修改 |
| DELETE | `/api/memos/{id}` | 删除 |

返回统一格式 `{ code, message, data }`，`code=0` 表示成功。

## 部署

阿里云 ECS 部署详见 [DEPLOY.md](./DEPLOY.md)。

## 项目结构

```
stock-calendar/
├── backend/                    Spring Boot
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/example/stockcalendar/
│       │   ├── StockCalendarApplication.java
│       │   ├── config/CorsConfig.java
│       │   ├── controller/StockMemoController.java
│       │   ├── dto/{ApiResponse,StockMemoDTO}.java
│       │   ├── entity/{StockMemo,OperationType}.java
│       │   ├── exception/GlobalExceptionHandler.java
│       │   └── repository/StockMemoRepository.java
│       └── resources/
│           ├── application.yml          dev (H2 控制台开)
│           └── application-prod.yml     prod (H2 控制台关)
├── frontend/                   Vue 2 + Element UI
│   ├── package.json
│   ├── vue.config.js
│   ├── babel.config.js
│   ├── public/index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── styles/global.scss
│       ├── api/stockMemo.js
│       ├── views/CalendarView.vue
│       └── components/
│           ├── CalendarGrid.vue
│           ├── DayCell.vue
│           ├── MemoListDialog.vue
│           └── MemoFormDialog.vue
└── DEPLOY.md
```
