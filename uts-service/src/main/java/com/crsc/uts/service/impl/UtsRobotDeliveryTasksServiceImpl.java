package com.crsc.uts.service.impl;


import com.crsc.uts.entity.UtsRobotDeliveryTasks;
import com.crsc.uts.mapper.UtsRobotDeliveryTasksMapper;
import com.crsc.uts.service.IUtsRobotDeliveryTasksService;

import org.springframework.stereotype.Service;
import org.springframework.context.annotation.Primary;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;



/**
 * @Description: AGV-任务
 * @Author: jeecg-boot
 * @Date:   2026-01-21
 * @Version: V1.0
 */
@Service(value = "utsRobotDeliveryTasksServiceImpl")
@Primary
public class UtsRobotDeliveryTasksServiceImpl extends ServiceImpl<UtsRobotDeliveryTasksMapper, UtsRobotDeliveryTasks> implements IUtsRobotDeliveryTasksService {

}
