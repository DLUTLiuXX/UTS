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
public class AgvGisWsMsg {
    private String capacityResourceObjectId;  //设备编号
    private Double longitude;                 //经度
    private Double latitude;                  //维度
    private Double azimuth;                   //方位角
    private String dateTime;                  //时间戳
    private String siteName;                  //设备名称
}
