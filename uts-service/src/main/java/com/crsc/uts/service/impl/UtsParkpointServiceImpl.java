package com.crsc.uts.service.impl;


import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.crsc.uts.entity.UtsParkpoint;
import com.crsc.uts.mapper.UtsParkpointMapper;
import com.crsc.uts.service.IUtsParkpointService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;

/**
 * @Description: UTS-停靠点
 * @Author: jeecg-boot
 * @Date: 2025-12-21
 * @Version: V1.0
 */
@Service(value = "utsParkpointServiceImpl")
@Primary
public class UtsParkpointServiceImpl extends ServiceImpl<UtsParkpointMapper, UtsParkpoint> implements IUtsParkpointService {

}
