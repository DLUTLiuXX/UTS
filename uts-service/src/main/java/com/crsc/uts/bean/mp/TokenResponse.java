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
public class TokenResponse {
    private String msg;
    private Integer code;
    private Long expire;
    private String userId;
    private String token;
}
