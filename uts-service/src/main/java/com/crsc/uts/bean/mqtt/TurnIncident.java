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
public class TurnIncident {

    private String capacityResourceObjectId;     //运力资源对象Id
    private VehicleState.Data data;  // 关键：将嵌套对象映射为内部类实例

    public static class Data {
        private String dateTime;                     //时间
        private Double latitude;                     //维度
        private String vehicleCode;                  //运力资源对象编号
        private String azimuth;                      //车头朝向（正东为零度，逆时针0-360度）
        private String direction;                    //方向：LEFT-左、RIGHT -右
        private Double longitude;                    //经度
    }


}
