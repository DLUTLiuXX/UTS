package com.crsc.uts.bean.robot;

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
public class RobotDeviceInfo {
    private String deviceId;
    private String deviceName;
    private String deviceSerialNumber;
    private String deviceType;
    private String productId;
    private String productName;
    private String storeId;
    private Integer maxGrid;
    private String building;
    private String area;
    private Integer status;
}
