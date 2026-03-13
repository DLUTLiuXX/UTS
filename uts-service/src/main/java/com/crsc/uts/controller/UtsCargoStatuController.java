package com.crsc.uts.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.crsc.uts.bean.mp.CargoStatus;
import com.crsc.uts.entity.UtsMobilePlatform;
import com.crsc.uts.service.IUtsMobilePlatformService;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * @author chenliangming
 * @description
 */
@RestController
@RequestMapping("/cargo")
@Slf4j
public class UtsCargoStatuController {

    @Autowired
    @Qualifier("utsMobilePlatformServiceImpl")
    private IUtsMobilePlatformService utsMobilePlatformService;
    @GetMapping(value = "/status")
    public Result<CargoStatus> robotStatus() {
        CargoStatus cargoStatus = new CargoStatus();
        QueryWrapper<UtsMobilePlatform> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("capacityResourceObjectType",0);
        List<UtsMobilePlatform> list = utsMobilePlatformService.list(queryWrapper);
        list.forEach(utsMobilePlatform -> {
            if(utsMobilePlatform.getShowstatus()!= null && utsMobilePlatform.getShowstatus() != 3 ){
                cargoStatus.setOnline(cargoStatus.getOnline() + 1);
            }
            if(utsMobilePlatform.getShowstatus()!= null && utsMobilePlatform.getShowstatus() == 3 ){
                cargoStatus.setOffline(cargoStatus.getOffline() + 1);
                cargoStatus.setPowerOff(cargoStatus.getPowerOff() + 1);
            }
            if(utsMobilePlatform.getShowstatus()!= null && utsMobilePlatform.getShowstatus() == 1 ){
                cargoStatus.setPartialFault(cargoStatus.getPartialFault()+1);
            }
        });
        return Result.OK(cargoStatus);
    }
}
