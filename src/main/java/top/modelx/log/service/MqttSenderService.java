package top.modelx.log.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.support.MessageBuilder;
import org.springframework.messaging.MessageChannel;
import org.springframework.stereotype.Service;

/**
 * mqtt消息发送服务
 * @author: hua
 * @date: 2025/07/27
 */
@Service
public class MqttSenderService {

    @Autowired
    private MessageChannel mqttOutboundChannel;

    public void sendMessage(String message) {
        mqttOutboundChannel.send(MessageBuilder.withPayload(message).build());
    }

    public void sendToTopic(String topic, String message) {
        mqttOutboundChannel.send(
                MessageBuilder.withPayload(message)
                        .setHeader("mqtt_topic", topic)
                        .build()
        );
    }
}