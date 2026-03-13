package com.crsc.uts.service.impl;


import com.crsc.uts.entity.UtsTaskStatusList;
import com.crsc.uts.mapper.UtsTaskStatusListMapper;
import com.crsc.uts.service.IUtsTaskStatusListService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 任务状态列表
 * @Author: jeecg-boot
 * @Date:   2026-01-20
 * @Version: V1.0
 */
@Service(value = "utsTaskStatusListServiceImpl")
@Primary
public class UtsTaskStatusListServiceImpl extends ServiceImpl<UtsTaskStatusListMapper, UtsTaskStatusList> implements IUtsTaskStatusListService {

}
