package top.modelx.log.service;

import com.alibaba.fastjson.JSONObject;
import top.modelx.log.model.MqttMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * MQTT 消息日志服务
 * @author: hua
 * @date: 2025/07/27
 */
@Service
public class MqttMessageLogService {

        private static final Logger log = LoggerFactory.getLogger(MqttMessageLogService.class);

        // 缓冲区大小
        private static final int BATCH_SIZE = 500;

        // 内存缓冲队列
        private final BlockingQueue<MqttMessage> buffer = new LinkedBlockingQueue<>(10000);

        @Autowired
        private JdbcTemplate jdbcTemplate;

        /**
         * 接收 MQTT 消息（由外部调用，如 MQTT 回调）
         */
        public void onMessageReceived(String rawMessage) {
            try {
                // 使用 FastJSON 解析
                JSONObject json = JSONObject.parseObject(rawMessage);

                String topic = json.getString("topic");
                String clientid = json.getString("clientid");
                String payload = json.getString("payload");
                Long timestampMs = json.getLong("timestamp");

                // 必要字段校验
                if (topic == null || topic.isEmpty()) {
                    log.warn("跳过消息：缺少 topic");
                    return;
                }
                if (clientid == null || clientid.isEmpty()) {
                    log.warn("跳过消息：缺少 clientid");
                    return;
                }
                if (timestampMs == null || timestampMs == 0) {
                    log.warn("跳过消息：无效 timestamp");
                    return;
                }

                // 转换时间戳为 LocalDateTime（UTC 时间）
                LocalDateTime receivedAt = LocalDateTime.ofInstant(
                        Instant.ofEpochMilli(timestampMs), java.time.ZoneOffset.UTC);

                // 创建消息对象并加入缓冲区
                MqttMessage message = new MqttMessage(topic, clientid, payload, receivedAt);
                boolean added = buffer.offer(message);
                if (!added) {
                    log.warn("缓冲区已满，丢弃来自 clientid={} 的消息", clientid);
                }

            } catch (Exception e) {
                log.error("解析MQTT消息失败，原始消息: {}", rawMessage, e);
            }
        }

        /**
         * 定时刷新缓冲区到数据库
         */
        @Scheduled(fixedDelay = 1000)
        public void flushBuffer() {
            if (buffer.isEmpty()) {
                return;
            }

            List<MqttMessage> batch = new ArrayList<>();

            int drained = buffer.drainTo(batch, BATCH_SIZE);
            log.info("从缓冲区中取出 {} 条消息", drained);

            if (batch.isEmpty()) {
                return;
            }

            try {
                long start = System.currentTimeMillis();

                String sql = "INSERT INTO mqtt_message_log (topic, clientid, payload, received_at) VALUES (?, ?, ?, ?)";

                jdbcTemplate.batchUpdate(sql, batch, batch.size(),
                        (ps, message) -> {
                            ps.setString(1, message.getTopic());
                            ps.setString(2, message.getClientid());
                            ps.setString(3, message.getPayload());
                            ps.setTimestamp(4, Timestamp.valueOf(message.getReceivedAt()));
                        });

                long duration = System.currentTimeMillis() - start;
                log.info("MQTT消息批量写入完成 | 数量: {}, 耗时: {}ms", batch.size(), duration);

            } catch (Exception e) {
                log.error("批量写入 mqtt_message_log 失败，{} 条消息丢失", batch.size(), e);
                // TODO: 可加入失败重试或落盘机制
            }
        }
    }

