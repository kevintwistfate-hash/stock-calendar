# 阿里云 ECS 部署指南

适用：Linux x64 ECS（CentOS 7+ / Ubuntu 20.04+）。前端用 Nginx 托管静态文件，后端用 systemd 管理 fat jar，单端口 80 对外。

---

## 1. 服务器准备

```bash
# CentOS / Aliyun Linux
sudo yum install -y java-1.8.0-openjdk nginx

# Ubuntu / Debian
sudo apt update && sudo apt install -y openjdk-8-jre-headless nginx
```

确认版本：

```bash
java -version
nginx -v
```

---

## 2. 本地构建产物

### 后端打包

```bash
cd backend
mvn clean package -DskipTests
# 产物：backend/target/stock-calendar.jar
```

### 前端打包

```bash
cd frontend
npm install
npm run build
# 产物：frontend/dist/
```

---

## 3. 上传到 ECS

```bash
# 在 ECS 上建立目录
sudo mkdir -p /opt/stock-calendar/data
sudo chown -R $USER:$USER /opt/stock-calendar

# 本地通过 scp 上传
scp backend/target/stock-calendar.jar root@<ECS_IP>:/opt/stock-calendar/app.jar
scp -r frontend/dist root@<ECS_IP>:/opt/stock-calendar/
```

最终目录结构：

```
/opt/stock-calendar/
├── app.jar              后端 fat jar
├── data/                H2 数据库文件落盘位置（自动创建 stockdb.mv.db）
└── dist/                前端静态文件
    ├── index.html
    └── assets/...
```

---

## 4. systemd 托管后端

新建 `/etc/systemd/system/stock-calendar.service`：

```ini
[Unit]
Description=Stock Calendar Backend
After=network.target

[Service]
Type=simple
User=root
WorkingDirectory=/opt/stock-calendar
ExecStart=/usr/bin/java -Xms256m -Xmx512m -jar -Dspring.profiles.active=prod /opt/stock-calendar/app.jar
SuccessExitStatus=143
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
```

启动：

```bash
sudo systemctl daemon-reload
sudo systemctl enable stock-calendar
sudo systemctl start stock-calendar
sudo systemctl status stock-calendar
sudo journalctl -u stock-calendar -f    # 查看实时日志
```

健康检查：

```bash
curl http://127.0.0.1:8081/api/memos?year=2026\&month=6
```

---

## 5. Nginx 反代配置

新建 `/etc/nginx/conf.d/stock-calendar.conf`（CentOS）或 `/etc/nginx/sites-available/stock-calendar`（Ubuntu，并 ln 到 `sites-enabled`）：

```nginx
server {
    listen 80;
    server_name _;     # 或填具体域名 / IP

    root /opt/stock-calendar/dist;
    index index.html;

    location / {
        try_files $uri $uri/ /index.html;
    }

    location /api/ {
        proxy_pass http://127.0.0.1:8081;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_read_timeout 30s;
    }

    gzip on;
    gzip_types text/plain text/css application/json application/javascript;
}
```

启用：

```bash
sudo nginx -t
sudo systemctl reload nginx
```

---

## 6. 阿里云安全组

控制台 → ECS 实例 → 安全组 → 入方向 → 添加：

| 协议 | 端口 | 源 | 用途 |
|---|---|---|---|
| TCP | 80 | 0.0.0.0/0 | HTTP |
| TCP | 22 | 你的公网 IP | SSH（建议限制源 IP）|

**不要**对外开放 8081（仅本机 Nginx 反代访问）。

---

## 7. 访问与验证

浏览器打开 `http://<ECS 公网 IP>/`，按本地端到端测试场景 1–8 验证一遍。

PC 与移动端各开一次，确认日历响应式正常。

---

## 8. H2 数据备份

H2 在文件模式下数据落在 `/opt/stock-calendar/data/stockdb.mv.db`，停服后直接 cp 即可：

```bash
sudo systemctl stop stock-calendar
cp /opt/stock-calendar/data/stockdb.mv.db /opt/backup/stockdb-$(date +%F).mv.db
sudo systemctl start stock-calendar
```

或加一条 crontab 每日 03:30 备份：

```cron
30 3 * * * /usr/bin/cp /opt/stock-calendar/data/stockdb.mv.db /opt/backup/stockdb-$(date +\%F).mv.db
```

---

## 9. 升级流程

```bash
# 上传新 jar 后
sudo systemctl restart stock-calendar

# 上传新 dist 后（无需重启 Nginx）
rm -rf /opt/stock-calendar/dist && tar xf dist.tgz -C /opt/stock-calendar/
```

---

## 10. 常见问题

**Q: 前端访问 /api 返回 502？**
A: 检查 `systemctl status stock-calendar`，确认后端 8081 已起；`curl http://127.0.0.1:8081/api/memos?year=2026&month=6` 直连验证。

**Q: H2 数据库锁定异常？**
A: 配置中已加 `AUTO_SERVER=TRUE` 允许多客户端访问；若仍报错请确保只启动一份后端进程。

**Q: 想上 HTTPS？**
A: 用 certbot 申请 Let's Encrypt 证书，把 `listen 80` 改为 `listen 443 ssl`，再加 80→443 跳转即可。
