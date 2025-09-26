package top.modelx.log.model;

import java.time.LocalDateTime;

/**
 * MqttMessage
 *
 * @author: hua
 * @date: 2025/07/25
 */
public class MqttMessage {
    private String topic;
    private String clientid;
    private String payload;
    private java.time.LocalDateTime receivedAt;

    public MqttMessage(String topic, String clientid, String payload, java.time.LocalDateTime receivedAt) {
        this.topic = topic;
        this.clientid = clientid;
        this.payload = payload;
        this.receivedAt = receivedAt;
    }

    public String getTopic() {
        return topic;
    }

    public void setTopic(String topic) {
        this.topic = topic;
    }

    public String getClientid() {
        return clientid;
    }

    public void setClientid(String clientid) {
        this.clientid = clientid;
    }

    public String getPayload() {
        return payload;
    }

    public void setPayload(String payload) {
        this.payload = payload;
    }

    public LocalDateTime getReceivedAt() {
        return receivedAt;
    }

    public void setReceivedAt(LocalDateTime receivedAt) {
        this.receivedAt = receivedAt;
    }
}