package com.crsc.uts.controller;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.crsc.uts.bean.mp.RobotStatus;
import com.crsc.uts.bean.robot.RobotLockerRequest;
import com.crsc.uts.bean.robot.RobotLockerResponse;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.RobotRequestService;
import com.crsc.uts.entity.UtsMobilePlatform;
import com.crsc.uts.service.IUtsMobilePlatformService;
import com.crsc.uts.service.robot.RobotService;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.api.vo.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author chenliangming
 * @description
 */
@RestController
@RequestMapping("/robot")
@Slf4j
public class UtsRobotController {

    @Autowired
    @Qualifier("utsMobilePlatformServiceImpl")
    private IUtsMobilePlatformService utsMobilePlatformService;

    @Value("${uts-robot.robotLocker}")
    private String robotLocker;
    @Value("${uts-robot.storeId}")
    private String storeId;
    @Autowired
    private RobotRequestService robotRequestService;

    @Autowired
    private RobotService robotService;

    @GetMapping(value = "/status")
    public Result<RobotStatus> robotStatus() {
        RobotStatus robotStatus = new RobotStatus();
        QueryWrapper<UtsMobilePlatform> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("capacityResourceObjectType", 0);
        List<UtsMobilePlatform> list = utsMobilePlatformService.list(queryWrapper);
        list.forEach(utsCapacityResource -> {
            if (utsCapacityResource.getIscharging() != null && utsCapacityResource.getIscharging() == 1) {
                robotStatus.setCharging(robotStatus.getCharging() + 1);
            }
            if (utsCapacityResource.getResidualfuel() != null && utsCapacityResource.getResidualfuel().intValue() <= 20) {
                robotStatus.setLowBattery(robotStatus.getLowBattery() + 1);
            }
            if (utsCapacityResource.getShowstatus() != null && utsCapacityResource.getShowstatus() == 3) {
                robotStatus.setOffline(robotStatus.getOffline() + 1);
            } else {
                robotStatus.setOnline(robotStatus.getOnline() + 1);
            }
            robotStatus.setLowTraffic(0);
            if (utsCapacityResource.getBrake() != null && utsCapacityResource.getBrake() >= 80) {
                robotStatus.setEmergencyStop(robotStatus.getEmergencyStop() + 1);
            }
            robotStatus.setPowerOff(0);
        });
        return Result.OK(robotStatus);
    }

    @SneakyThrows
    @PostMapping(value = "/locker/action")
    public Result<String> robotAction(@RequestBody RobotLockerRequest request) {
        request.setStoreId(storeId);
        RobotLockerResponse robotLockerResponse = robotRequestService.put(request, robotLocker, RobotLockerResponse.class);
        log.info("调用仓门控制接口返回的信息：" + JSON.toJSONString(robotLockerResponse));
        if (robotLockerResponse.getData()){
            Thread.sleep(DateTimeUtil.SECOND);
            new Thread(() -> {
                try {
                    robotService.syncDeviceList();
                } catch (InterruptedException e) {
                    log.error(e.getMessage(),e);
                }
            }).start();
            Thread.sleep(DateTimeUtil.SECOND);
            return Result.OK("操作成功！");
        }else {
            return Result.error("操作失败！");
        }
    }
}
