package com.crsc.uts.service.impl;

import com.crsc.uts.mapper.UtsTaskMapper;
import com.crsc.uts.service.IUtsTaskService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import com.crsc.uts.entity.UtsTask;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 任务指令
 * @Author: jeecg-boot
 * @Date:   2025-12-22
 * @Version: V1.0
 */
@Service(value = "utsTaskServiceImpl")
@Primary
public class UtsTaskServiceImpl extends ServiceImpl<UtsTaskMapper, UtsTask> implements IUtsTaskService {

}
