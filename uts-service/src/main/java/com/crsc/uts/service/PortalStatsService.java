package com.crsc.uts.service;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.controller.UtsPortalWsServer;
import com.crsc.uts.entity.UtsMobilePlatform;
import com.crsc.uts.entity.UtsRobotDevice;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * @author chenliangming
 * @description
 */
@Component
@EnableScheduling
@Slf4j
public class PortalStatsService {

    @Autowired
    private UtsPortalWsServer utsPortalWsServer;


    @Autowired
    private PortalDataService portalDataService;

    @Qualifier("utsRobotDeviceServiceImpl")
    @Autowired
    private IUtsRobotDeviceService utsRobotDeviceService;

    @Qualifier("utsMobilePlatformServiceImpl")
    @Autowired
    private IUtsMobilePlatformService utsMobilePlatformService;

    /**
     * 发送状态信息,周期：5秒
     */
    @Scheduled(fixedRate = 5000)
    private void sendPortalWs() throws InterruptedException {
        utsPortalWsServer.sendAllMessage(portalDataService.portalMsgGet());
    }
}
