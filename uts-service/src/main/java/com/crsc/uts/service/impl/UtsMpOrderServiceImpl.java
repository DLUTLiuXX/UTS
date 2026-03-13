package com.crsc.uts.service.impl;

import com.crsc.uts.mapper.UtsMpOrderMapper;
import com.crsc.uts.service.IUtsMpOrderService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crsc.uts.entity.UtsMpOrder;

/**
 * @Description: 移动平台订单
 * @Author: jeecg-boot
 * @Date:   2026-01-19
 * @Version: V1.0
 */
@Service(value = "utsMpOrderServiceImpl")
@Primary
public class UtsMpOrderServiceImpl extends ServiceImpl<UtsMpOrderMapper, UtsMpOrder> implements IUtsMpOrderService {

}
