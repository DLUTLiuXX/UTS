package com.crsc.uts.service;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.bean.mp.DevPage;
import com.crsc.uts.bean.mp.DevResponse;
import com.crsc.uts.common.BeanUtil;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.DeviceRequestService;
import com.crsc.uts.entity.UtsSite;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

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
public class DevSiteService {

    @Value("${uts-device.getSitePage}")
    private String getSitePage;

    @Autowired
    private DeviceRequestService deviceRequestService;

    @Qualifier("utsSiteServiceImpl")
    @Autowired
    private IUtsSiteService utsSiteService;

    /**
     * 定期获取站点信息,周期：1分钟
     */
    @Scheduled(fixedRate = DateTimeUtil.MINUTE)
    private void getSites() throws InterruptedException {
        Thread.sleep(DateTimeUtil.SECOND * 2);
        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("current", 1);
        requestParams.put("size", 100);
        requestParams.put("businessType", 0);
        requestParams.put("showCar", 1);
        DevResponse result = deviceRequestService.get(getSitePage, requestParams, DevResponse.class);
        log.debug("获取到站点列表信息：" + JSON.toJSONString(result.getData()));
        DevPage devPage = BeanUtil.objectTobean(result.getData(), DevPage.class);
        List records = devPage.getRecords();
        records.forEach(element -> {
            UtsSite utsSite = BeanUtil.objectTobean(element, UtsSite.class);
            utsSite.setId(utsSite.getSiteid());
            utsSiteService.saveOrUpdate(utsSite);
        });
    }
}
