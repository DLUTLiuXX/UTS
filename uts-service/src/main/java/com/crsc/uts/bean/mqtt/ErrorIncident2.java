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
public class ErrorIncident2 {

    private String capacityResourceObjectId;      //运力资源对象Id
    private VehicleState.Data data;  // 关键：将嵌套对象映射为内部类实例

    public static class Data {
        private String vehicleCode;                   //运力资源对象编号
        private String code;                          //错误码
        private String errorMessage;                  //错误信息
        private String errorState;                    //TRIGGER-触发、RELIEVE-解除
        private String longitude;                    //经度
        private String latitude;                     //维度
        private String azimuth;                      //车头朝向（正东为零度，逆时针0-360度）
    }


}



