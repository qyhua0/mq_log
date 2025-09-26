package top.modelx.log.service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.integration.annotation.MessageEndpoint;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.messaging.Message;
import org.springframework.stereotype.Service;

/**
 * @Description: mqtt消息接收者
 * @author: hua
 * @date: 2025/07/27
 */
@MessageEndpoint
@Service
public class MqttMessageReceiver {

    @Autowired
    MqttMessageLogService mqttMessageLogService;

    @ServiceActivator(inputChannel = "mqttInputChannel")
    public void handleMessage(Message<?> message) {
        String topic = message.getHeaders().get("mqtt_receivedTopic").toString();
        String payload = message.getPayload().toString();
        System.out.printf("Received message from [%s]: %s%n", topic, payload);
        mqttMessageLogService.onMessageReceived(payload);

    }
}