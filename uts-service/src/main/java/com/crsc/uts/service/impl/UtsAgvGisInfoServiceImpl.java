package com.crsc.uts.service.impl;


import com.crsc.uts.entity.UtsAgvGisInfo;
import com.crsc.uts.mapper.UtsAgvGisInfoMapper;
import com.crsc.uts.service.IUtsAgvGisInfoService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: agv的gis信息
 * @Author: jeecg-boot
 * @Date:   2026-01-13
 * @Version: V1.0
 */
@Service(value = "utsAgvGisInfoServiceImpl")
@Primary
public class UtsAgvGisInfoServiceImpl extends ServiceImpl<UtsAgvGisInfoMapper, UtsAgvGisInfo> implements IUtsAgvGisInfoService {

}
