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
public class VehicleState {
    private String capacityResourceObjectId;    //运力资源对象Id
    private Data data;  // 关键：将嵌套对象映射为内部类实例


    @lombok.Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class Data {
        private String dateTime;                    //时间
        private double throttle;                    //油门开度（0-100）%
        private String controlMode;                 //控制模式 Standby、Manual-手动、 Auto-自动
        private int speedLimitState;                //速度极限状态
        private double longitude;                   //经度
        private String shift;                       //档位：R = 0、P = 1、N = 2、D = 3
        private String vehicleCode;                 //运力资源对象编号
        private String msgId;                       //消息Id
        private double azimuth;                     //车头朝向（正东为零度，逆时针0-360度）
        private double speed;                       //速度
        private double quality;                     //定位质量
        private double brake;                       //刹车力度（0-100）%
        private String driveMode;                   //驾驶模式：Standby、Manual-手动、 Auto-自动
        private String locationState;               //定位状态
        private double steerAngle;                  //前轮摆角
    }


}
