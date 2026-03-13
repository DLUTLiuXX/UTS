package com.crsc.uts.service.impl;

import com.crsc.uts.entity.UtsAgvPointList;
import com.crsc.uts.mapper.UtsAgvPointListMapper;
import com.crsc.uts.service.IUtsAgvPointListService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 机器人点位
 * @Author: jeecg-boot
 * @Date:   2025-12-25
 * @Version: V1.0
 */
@Service(value = "utsAgvPointListServiceImpl")
@Primary
public class UtsAgvPointListServiceImpl extends ServiceImpl<UtsAgvPointListMapper, UtsAgvPointList> implements IUtsAgvPointListService {

}
