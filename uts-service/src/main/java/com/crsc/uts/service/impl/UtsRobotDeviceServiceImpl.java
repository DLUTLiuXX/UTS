package com.crsc.uts.service.impl;

import com.crsc.uts.mapper.UtsRobotDeviceMapper;
import com.crsc.uts.service.IUtsRobotDeviceService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import com.crsc.uts.entity.UtsRobotDevice;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 机器人设备信息
 * @Author: jeecg-boot
 * @Date:   2025-12-25
 * @Version: V1.0
 */
@Service(value = "utsRobotDeviceServiceImpl")
@Primary
public class UtsRobotDeviceServiceImpl extends ServiceImpl<UtsRobotDeviceMapper, UtsRobotDevice> implements IUtsRobotDeviceService {

}
