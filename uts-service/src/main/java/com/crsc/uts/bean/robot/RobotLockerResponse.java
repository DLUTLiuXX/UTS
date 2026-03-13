package com.crsc.uts.bean.robot;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

/**
 * @author chenliangming
 * @description 开关仓返回结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class RobotLockerResponse {
   private String msg;
   private Integer code;
   private Boolean data;
}
