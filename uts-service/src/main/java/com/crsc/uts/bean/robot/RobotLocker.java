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
public class RobotLocker {
    private String lockerId;
    private Integer status;
    private Integer errCode;
    private List<String> lockerIds;
}
