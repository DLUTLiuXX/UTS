package com.crsc.uts.bean.mp;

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
public class RobotStatus {
    private Integer online = 0;
    private Integer charging = 0;
    private Integer lowBattery = 0;
    private Integer lowTraffic = 0;
    private Integer offline = 0;
    private Integer emergencyStop = 0;
    private Integer powerOff = 0;
}
