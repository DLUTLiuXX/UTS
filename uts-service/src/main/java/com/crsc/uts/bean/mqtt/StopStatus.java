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
public class StopStatus {

    private String capacityResourceObjectId;     //运力资源对象Id
    private VehicleState.Data data;  // 关键：将嵌套对象映射为内部类实例

    public static class Data {
        private String status;             //停车状态：PARKING-正在停车、PARKED-已停车
    }

}