package com.crsc.uts.bean.robot;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.util.List;

/**
 * @author chenliangming
 * @description
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class RobotStatusInfo {
    private Boolean isOffline;
    private Boolean isIdle;
    private Boolean isCharging;
    private Boolean isEmergentStop;
    private String relevanceId;
    private String relevanceKey;
    private String currentPositionMarker;
    private Integer powerPercent;
    private String floor;
    private String updated;
    private List<RobotLocker> lockers;
}
