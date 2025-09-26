package top.modelx.log.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentLinkedQueue;

/**
 * 日志批量写入服务
 *
 * @author: hua
 * @date: 2025/07/27
 */
@Service
public class LogBatchService {

    private static final Logger log = LoggerFactory.getLogger(LogBatchService.class);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    // 缓冲队列（线程安全，高并发写入）
    private final ConcurrentLinkedQueue<LogEntry> buffer = new ConcurrentLinkedQueue<>();

    // 批量配置
    private static final int BATCH_SIZE = 2000;

    /**
     * 接收单条日志，加入缓冲队列
     */
    public void enqueueLog(String routingKey, String payload, String messageId, Long timestamp) {
        buffer.offer(new LogEntry(routingKey, payload, messageId, timestamp));
    }

    /**
     * 定时任务：每秒检查一次是否需要批量写入
     * 每 1 秒执行一次
     */
    @Scheduled(fixedDelay = 1000)
    public void flushBuffer() {
        if (buffer.isEmpty()) {
            return;
        }

        List<LogEntry> batch = new ArrayList<>();
        int count = 0;

        while (!buffer.isEmpty() && count < BATCH_SIZE) {
            LogEntry entry = buffer.poll();
            if (entry != null) {
                batch.add(entry);
                count++;
            }
        }

        if (batch.isEmpty()) {
            return;
        }

        try {
            long start = System.currentTimeMillis();

            //这部分是保存总表，根据需要调整，前期建议保存，后续恢复
            String sql = "INSERT INTO event_log (routing_key, payload, message_id, created_at) VALUES (?, ?, ?, ?)" ;

            jdbcTemplate.batchUpdate(sql, batch, batch.size(),
                    (ps, entry) -> {
                        ps.setString(1, entry.routingKey);
                        ps.setString(2, entry.payload);
                        ps.setString(3, entry.messageId);
                        ps.setTimestamp(4, Timestamp.valueOf(entry.createdAt));
                    });


            long duration = System.currentTimeMillis() - start;
            log.info("批量写入完成 | 数量: {}, 耗时: {}ms", batch.size(), duration);

        } catch (Exception e) {
            log.error("批量写入失败，{} 条日志未保存", batch.size(), e);
        }
    }

    // 内部数据结构
    class LogEntry {
        String routingKey;
        String payload;
        String messageId;
        Long timestamp;
        LocalDateTime createdAt;

        LogEntry(String routingKey, String payload, String messageId, Long timestamp) {
            this.routingKey = routingKey;
            this.payload = payload;
            this.messageId = messageId;
            this.timestamp = timestamp;
            this.createdAt = timestamp != null ?
                    LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(timestamp), java.time.ZoneId.systemDefault()) :
                    LocalDateTime.now();
        }
    }
}