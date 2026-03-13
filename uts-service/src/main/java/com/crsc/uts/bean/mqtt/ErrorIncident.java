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
public class ErrorIncident {

    private String capacityResourceObjectId;     //运力资源对象Id
    private VehicleState.Data data;  // 关键：将嵌套对象映射为内部类实例

    public static class Data {
        private String dateTime;                     //时间
        private String latitude;                     //维度
        private String vehicleCode;                  //运力资源对象编号
        private String azimuth;                      //车头朝向（正东为零度，逆时针0-360度）
        private String longitude;                    //经度
        private String faultMessage;                 //故障信息
        private String faultLevel;                   //故障级别
        private String capacityResourceId;           //车辆Id
        private String faultCode;                    //故障码
        private String faultModule;                  //故障模块
        private String uniqueFaultCode;              //唯一故障码
        private String positionValid;                //位置是否有效
        private String faultType;                    //故障类型:RELIEVE-解除、GEN-触发
    }

}