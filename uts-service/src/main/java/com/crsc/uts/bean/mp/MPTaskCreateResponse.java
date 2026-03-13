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
public class MPTaskCreateResponse {
    private String parkPointId;//停靠点id
    private String drivingMissionId;//指令id
    private String capacityResourceId;//运力单元id
    private Integer parkPointNum;
    private String capacityResourceObjectId;//车辆id
    private String dockName; //停靠点名称
}
