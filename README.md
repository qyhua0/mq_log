# 📓 队列消息保存mysql

基于 Java 8 + Spring Boot 2 的轻量级日记服务，用于将 EMQX 社区版（v5.8.7）接收到的 MQTT 消息持久化到 MySQL，并同步发送副本至 RabbitMQ，实现双写保障与消息备份。

## ✨ 核心功能
- 通过 EMQX 规则配置 接收 MQTT 副本消息保存mysql
- RabbitMQ消息副本持久化


## 🛠 技术栈
- Java 8 + Spring Boot 2
- MySQL 5.7+
- RabbitMQ 3.8+
- EMQX 5.8.7（社区版）

欢迎 Star ⭐ 与贡献！