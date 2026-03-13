package com.crsc.uts.bean.mqtt;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author chenliangming
 * @description
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class MqttMsg {
    private String msgBody;
    private Long msgId;
    private Integer msgSource;
    private String msgType;
    private String msgTypeName;
    private Integer seconds;
    private Long time;
}
