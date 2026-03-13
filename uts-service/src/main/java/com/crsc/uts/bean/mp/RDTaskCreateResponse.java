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
public class RDTaskCreateResponse {
    private String outTaskId;   //任务ID
    private String deviceId;    //使用设备ID
    private String lockerId;    //仓位ID
}