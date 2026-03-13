package com.crsc.uts.service.impl;


import com.crsc.uts.entity.UtsMobilePlatform;
import com.crsc.uts.mapper.UtsMobilePlatformMapper;
import com.crsc.uts.service.IUtsMobilePlatformService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

/**
 * @Description: 运力资源
 * @Author: jeecg-boot
 * @Date:   2025-12-23
 * @Version: V1.0
 */
@Service(value = "utsMobilePlatformServiceImpl")
@Primary
public class UtsMobilePlatformServiceImpl extends ServiceImpl<UtsMobilePlatformMapper, UtsMobilePlatform> implements IUtsMobilePlatformService {

}
