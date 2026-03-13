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
public class RobotPoint {
     private String id;
     private String name;
     private int floor;
     private String type;
     private int status;
}
