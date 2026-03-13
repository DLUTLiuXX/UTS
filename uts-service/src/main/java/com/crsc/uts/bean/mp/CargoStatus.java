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
public class CargoStatus {
    private Integer online = 0;
    private Integer partialFault = 0;
    private Integer containerTraffic = 0;
    private Integer routerTraffic = 0;
    private Integer offline = 0;
    private Integer powerOff = 0;


}
