package com.crsc.uts.service.robot;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.bean.robot.RobotPoint;
import com.crsc.uts.bean.robot.RobotResponse;
import com.crsc.uts.common.BeanUtil;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.RobotRequestService;
import com.crsc.uts.entity.UtsAgvPointList;
import com.crsc.uts.entity.UtsSite;
import com.crsc.uts.service.IUtsAgvPointListService;
import com.crsc.uts.service.IUtsSiteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;


import java.time.Instant;
import java.time.LocalDate;
import java.util.Date;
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
public class AgvPointList {

    @Value("${uts-robot.pointList}")
    private String pointList;

    @Value("${uts-robot.storeId}")
    private String storeId;

    @Autowired
    private RobotRequestService robotRequestService;

    @Qualifier("utsAgvPointListServiceImpl")
    @Autowired
    private IUtsAgvPointListService utsAgvPointListService;
    /**
     * 定期获取机器人点位清单,周期：1分钟
     */
    @Scheduled(fixedRate = DateTimeUtil.MINUTE)
    public void syncPointList() throws InterruptedException {
        Thread.sleep(DateTimeUtil.SECOND * 3);
        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("storeId", storeId);
        RobotResponse robotResponse = robotRequestService.get(pointList, requestParams, RobotResponse.class);
        //log.info("获取到机器人点位列表信息：" + JSON.toJSONString(robotResponse));
        List<Map<String,Object>> mapList = (List<Map<String,Object>>)robotResponse.getData();
        mapList.forEach(element->{
            UtsAgvPointList utsAgvPointList = BeanUtil.objectTobean(element, UtsAgvPointList.class);
            utsAgvPointList.setUpdatedAt(new Date());
            utsAgvPointListService.saveOrUpdate(utsAgvPointList);
        });

    }
}
