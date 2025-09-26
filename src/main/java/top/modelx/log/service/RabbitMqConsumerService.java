package top.modelx.log.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * @Description: 消息批量保存服务
 * @author: hua
 * @date: 2025/07/27
 **/
@Service
public class RabbitMqConsumerService {
    private static final Logger log = LoggerFactory.getLogger(RabbitMqConsumerService.class);


    @Autowired
    private LogBatchService logBatchService;


    /**
     * 监听队列
     *
     * @param message
     */
    @RabbitListener(queues = "queue_storage")
    public void receiveMessage(Message message) {

        String body = new String(message.getBody());

        String routingKey = message.getMessageProperties().getReceivedRoutingKey();
        String messageId = message.getMessageProperties().getMessageId();
        String contentType = message.getMessageProperties().getContentType();
        Long timestamp = message.getMessageProperties().getTimestamp() != null ?
         message.getMessageProperties().getTimestamp().getTime() : System.currentTimeMillis();

        //打印或保存完整信息
        System.out.println("===================================");
        System.out.println("消息主题 (Routing Key): " + routingKey);
        System.out.println("消息内容: " + body);
        System.out.println("消息ID: " + messageId);
        System.out.println("内容类型: " + contentType);
        System.out.println("时间戳: " + (timestamp != null ? timestamp : "N/A"));
        System.out.println("===================================");

        try {
            logBatchService.enqueueLog(routingKey, body, messageId, timestamp);
        } catch (Exception e) {
            log.error("❌ 消费消息失败", e);
        }
    }
}
