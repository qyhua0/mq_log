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
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='RabbitMQ事件全量日志表'

CREATE TABLE `mqtt_message_log` (
                                    `id` bigint(20) NOT NULL AUTO_INCREMENT,
                                    `topic` varchar(500) NOT NULL COMMENT 'MQTT主题',
                                    `clientid` varchar(100) NOT NULL COMMENT '客户端ID',
                                    `payload` text COMMENT '消息内容',
                                    `received_at` datetime(3) NOT NULL COMMENT '接收时间',
                                    `created_at` datetime(3) DEFAULT CURRENT_TIMESTAMP(3) COMMENT '记录入库时间',
                                    PRIMARY KEY (`id`),
                                    KEY `idx_clientid_created_at` (`clientid`,`created_at`),
                                    KEY `idx_topic` (`topic`(191)),
                                    KEY `idx_received_at` (`received_at`)
) ENGINE=InnoDB AUTO_INCREMENT=1 DEFAULT CHARSET=utf8mb4 COMMENT='MQTT消息原始日志'