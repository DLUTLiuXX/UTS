package com.crsc.uts.bean.robot;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author chenliangming
 * @description 开关仓门请求参数
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class RobotLockerRequest {
    private String storeId;
    // 舱体ID
    private String deviceId;
    // 储物柜ID
    private String lockerId;
    // 动作：OPEN、CLOSE
    private String action;
}
