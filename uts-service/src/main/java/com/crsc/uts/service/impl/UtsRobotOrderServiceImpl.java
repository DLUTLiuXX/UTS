package com.crsc.uts.service.impl;


import com.crsc.uts.entity.UtsRobotOrder;
import com.crsc.uts.mapper.UtsRobotOrderMapper;
import com.crsc.uts.service.IUtsRobotOrderService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: AGV-订单
 * @Author: jeecg-boot
 * @Date:   2026-01-20
 * @Version: V1.0
 */
@Service(value = "utsRobotOrderServiceImpl")
@Primary
public class UtsRobotOrderServiceImpl extends ServiceImpl<UtsRobotOrderMapper, UtsRobotOrder> implements IUtsRobotOrderService {

}
