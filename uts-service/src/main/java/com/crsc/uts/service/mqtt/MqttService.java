package com.crsc.uts.service.mqtt;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.bean.mqtt.MqttMsg;
import com.crsc.uts.common.invoke.OperationManager;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.annotation.ServiceActivator;
import org.springframework.integration.channel.DirectChannel;
import org.springframework.integration.core.MessageProducer;
import org.springframework.integration.mqtt.core.MqttPahoClientFactory;
import org.springframework.integration.mqtt.inbound.MqttPahoMessageDrivenChannelAdapter;
import org.springframework.integration.mqtt.support.DefaultPahoMessageConverter;
import org.springframework.integration.mqtt.support.MqttHeaders;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.MessageHandler;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.UUID;

@Configuration
@Slf4j
@Component
public class MqttService {

    @Value("${mqtt.normalTopic}")
    private String normalTopic;

    @Value("${mqtt.importantTopic}")
    private String importantTopic;

    @Value("${mqtt.clientId}")
    private String clientId;

    @Bean
    public MessageChannel mqttInputChannel() {
        return new DirectChannel();
    }

    @Bean
    public MessageProducer inbound(MqttPahoClientFactory mqttClientFactory) {
        MqttPahoMessageDrivenChannelAdapter adapter =
                new MqttPahoMessageDrivenChannelAdapter(
                        "uts-" + UUID.randomUUID(),
                        mqttClientFactory, importantTopic, normalTopic
                ); // 订阅主题通配符
        adapter.setCompletionTimeout(5000);
        adapter.setConverter(new DefaultPahoMessageConverter());
        adapter.setQos(2);
        adapter.setOutputChannel(mqttInputChannel());
        return adapter;
    }

    @Bean
    @ServiceActivator(inputChannel = "mqttInputChannel")
    public MessageHandler handler() {
        return message -> new Thread(() -> {
            String topic = message.getHeaders().get(MqttHeaders.RECEIVED_TOPIC).toString();
            String payload = message.getPayload().toString();
//            System.out.println("收到MQTT消息 - 主题: " + topic + ", 内容: " + payload);
            MqttMsg mqttMsg = JSON.parseObject(payload, MqttMsg.class);
            if (mqttMsg != null) {
                processMqttMsg(mqttMsg);
            }
        }).start();
    }

    private void processMqttMsg(MqttMsg mqttMsg) {
        if (!StringUtils.hasText(mqttMsg.getMsgType())) {
            return;
        }
        OperationManager.invokeApi(mqttMsg);
    }
}
