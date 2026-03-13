package com.crsc.uts.service.impl;

import com.crsc.uts.entity.UtsSite;
import com.crsc.uts.mapper.UtsSiteMapper;
import com.crsc.uts.service.IUtsSiteService;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Service;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;

import java.util.Collection;


/**
 * @Description: 站点信息
 * @Author: jeecg-boot
 * @Date:   2025-12-20
 * @Version: V1.0
 */
@Service(value = "utsSiteServiceImpl")
@Primary
public class UtsSiteServiceImpl extends ServiceImpl<UtsSiteMapper, UtsSite> implements IUtsSiteService {
}
