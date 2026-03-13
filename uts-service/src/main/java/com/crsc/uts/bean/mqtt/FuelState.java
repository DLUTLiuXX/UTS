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
public class FuelState {
    private String capacityResourceObjectId;  //运力资源对象Id
    private Long messageId;                    //消息ID
    private Long serialNumber;                 //序列号
    private Long capacityResourceId;           //运力资源ID
    private Long dateTime;                     //时间戳
    private Integer msgSource;                 //消息来源
    public FuelState.Data data;  // 关键：将嵌套对象映射为内部类实例

    @lombok.Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class Data {
        private Double ammeter;      //电流
        private Double odometer;     //累计里程
        private Boolean rfCharge;    //无线充电状态
        private Double residualFuel; //剩余电量
        private Boolean chargerConn; //充电器连接状态
        private Double temperature;  //电池温度
        private String onlineTime;   //在线时间
        private String vehicleCode;  //运力资源对象编号
        private String msgId;        //消息Id
        private Boolean isCharging;  //是否正在充电
        private Double endurance;    //续航里程
        private Double voltage;      //电池电压
    }

}
