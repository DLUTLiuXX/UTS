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
public class DevResponse {
    private Integer code;
    private String msg;
    private Boolean status;
    private Object data;
    private String logId;
    private Integer responseCode;
}
