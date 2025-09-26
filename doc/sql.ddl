CREATE TABLE `event_log` (
                             `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
                             `routing_key` varchar(255) DEFAULT NULL COMMENT 'RabbitMQ原始路由键（主题）',
                             `payload` varchar(4000) NOT NULL COMMENT '消息体内容（JSON格式）',
                             `message_id` varchar(100) DEFAULT NULL COMMENT '消息唯一ID（用于幂等）',
                             `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '日志写入时间（UTC+8）',
                             PRIMARY KEY (`id`),
                             KEY `idx_routing_key` (`routing_key`) USING BTREE,
                             KEY `idx_message_id` (`message_id`) USING BTREE,
                             KEY `idx_created_at` (`created_at`) USING BTREE,
                             KEY `idx_routing_key_created` (`routing_key`,`created_at`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=13275139 DEFAULT CHARSET=utf8mb4 COMMENT='RabbitMQ事件全量日志表'