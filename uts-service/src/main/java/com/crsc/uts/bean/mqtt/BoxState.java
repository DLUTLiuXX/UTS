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
public class BoxState {

    private String capacityResourceObjectId;     //运力资源对象Id
    private BoxState.Data data;  // 关键：将嵌套对象映射为内部类实例


    @lombok.Data
    @AllArgsConstructor
    @NoArgsConstructor
    @ToString
    public static class Data {
        private String vehicleCode;                  //运力资源对象编号
        private String msgId;                        //消息Id
        private int boxIndex;                        //格口号
        private String state;                        //格口状态 Opened - 打开 Closed - 关闭
    }

}