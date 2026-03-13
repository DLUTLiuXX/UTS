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
public class ReportRequest {
    private String capacityResourceObjectId;     //运力资源对象Id
    private VehicleState.Data data;  // 关键：将嵌套对象映射为内部类实例

    public static class Data {
        private String dateTime;                     //时间
        private int code;
        private double latitude;                	 //维度
        private int assistLevel;                     //辅助上报级别
        private String vehicleCode;	                 //运力资源对象编号
        private double azimuth;	                     //车头朝向（正东为零度，逆时针0-360度）
        private String message;	                     //辅助上报消息内容
        private String type;	                     //辅助上报消息类型  NO_PATH - 无路可通行  COLLISION_DETECT - 防撞触发 ICAN_30 - ICAN_30 SOFTWARE_STOP - 软件急停 MANUAL_CONTROL_LIMIT - 禁止遥控 VEHICLE_BUTTON_STOP - 车端按键急停
        private String eventTime;	                 //事件时间
        private int ID;	                             //辅助上报Id
        private String state;	                     //状态 TRIGGER - 触发 RELIEVE - 解除
        private double longitude;	                 //经度

    }


}





