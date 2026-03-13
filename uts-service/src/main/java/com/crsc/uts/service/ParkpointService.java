package com.crsc.uts.service;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.bean.mp.DevPage;
import com.crsc.uts.bean.mp.DevResponse;
import com.crsc.uts.common.BeanUtil;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.DeviceRequestService;
import com.crsc.uts.entity.UtsParkpoint;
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
public class ParkpointService {

    @Value("${uts-device.getParkpointPage}")
    private String getParkpointPage;

    @Value("${uts-device.getSitePage}")
    private String getSitePage;

    @Autowired
    private DeviceRequestService deviceRequestService;

    @Qualifier("utsParkpointServiceImpl")
    @Autowired
    private IUtsParkpointService utsParkpointService;

    @Qualifier("utsSiteServiceImpl")
    @Autowired
    private IUtsSiteService utsSiteService;

    /**
     * 定期获取停靠点信息,周期：1分钟
     */
    @Scheduled(fixedRate = DateTimeUtil.MINUTE)
    private void getParkpoint() throws InterruptedException {
        List<UtsSite> list = utsSiteService.list();
        for (UtsSite item : list) {
            String siteId = item.getSiteid();
            Map<String, Object> requestParams = new HashMap<>();
            String url = getParkpointPage + "?current=" + 1 + "&size=" + 100 + "&siteId=" + siteId + "&businessType=" + 0;
            DevResponse result = deviceRequestService.get(url, requestParams, DevResponse.class);
            //log.info("停靠点列表信息：" + JSON.toJSONString(result.getData()));
            DevPage devPage = BeanUtil.objectTobean(result.getData(), DevPage.class);
            List records = devPage.getRecords();
            records.forEach(element -> {
                UtsParkpoint utsParkpoint = BeanUtil.objectTobean(element, UtsParkpoint.class);
                utsParkpoint.setId(utsParkpoint.getParkPointId());
                utsParkpointService.saveOrUpdate(utsParkpoint);
            });
        }
    }
}
