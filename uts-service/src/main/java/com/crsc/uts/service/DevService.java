package com.crsc.uts.service;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.bean.business.BusinessTask;
import com.crsc.uts.bean.business.BusinessTaskStep;
import com.crsc.uts.bean.mp.DevPage;
import com.crsc.uts.bean.mp.DevResponse;
import com.crsc.uts.bean.mp.MPTaskCreateResponse;
import com.crsc.uts.common.BeanUtil;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.DeviceRequestService;
import com.crsc.uts.common.UtsConstants;
import com.crsc.uts.entity.UtsMobilePlatform;
import com.crsc.uts.entity.UtsTask;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.*;

/**
 * @author chenliangming
 * @description
 */
@Component
@EnableScheduling
@Slf4j
public class DevService {

    @Value("${uts-device.getCapacityResourceRelaPage}")
    private String getCapacityResourceRelaPage;

    @Autowired
    private DeviceRequestService deviceRequestService;

    @Qualifier("utsMobilePlatformServiceImpl")
    @Autowired
    private IUtsMobilePlatformService utsMobilePlatformService;

    @Autowired
    private TaskProcessor taskProcessor;

    // 大车-移动的接口

    @Value("${uts-device.createAndRunWithTargetParkPoint}")
    private String createAndRunWithTargetParkPoint;

    /**
     * 定期获取移动平台信息,周期：10s
     */
    @Scheduled(fixedRate = DateTimeUtil.SECOND * 10)
    private void getCapacityResource() throws InterruptedException {
        Thread.sleep(DateTimeUtil.SECOND * 2);
        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("current", 1);
        requestParams.put("size", 100);
        DevResponse result = deviceRequestService.get(getCapacityResourceRelaPage, requestParams, DevResponse.class);
        log.debug("获取到运力资源列表信息：" + JSON.toJSONString(result.getData()));
        DevPage devPage = BeanUtil.objectTobean(result.getData(), DevPage.class);
        List records = devPage.getRecords();
        records.forEach(element -> {
            UtsMobilePlatform utsMobilePlatform = BeanUtil.objectTobean(element, UtsMobilePlatform.class);
            utsMobilePlatform.setId(utsMobilePlatform.getCapacityresourceid());
            UtsMobilePlatform byId = utsMobilePlatformService.getById(utsMobilePlatform.getCapacityresourceid());
            if (byId != null) {
                byId.setShowstatus(utsMobilePlatform.getShowstatus());
                utsMobilePlatformService.saveOrUpdate(utsMobilePlatform);
                return;
            }
            utsMobilePlatformService.saveOrUpdate(utsMobilePlatform);
        });
    }

    /**
     * 创建移动平台任务
     *
     * @param task
     */
    public void createAndRunWithTargetParkPoint(UtsTask task) {
        task.setId(UUID.randomUUID().toString());
        BusinessTask taskInfo = taskProcessor.getTaskInfo();
        if (taskInfo != null) {
            log.error("移动平台正在执行任务，请稍候再试！");
            throw new RuntimeException("移动平台正在执行任务，请取消正在执行的任务或稍候再试！");
        }
        // 当前测试阶段，只有去接驳点才会触发任务
//        if (task.getTargetparkpointid().equals(TaskProcessor.transferPoint)) {
//            BusinessTask businessTask = new BusinessTask();
//            businessTask.setTaskStep(BusinessTaskStep.STEP_1);
//            businessTask.setUtsTask(task);
//            taskProcessor.updateTaskInfo(businessTask);
//            task.setStatus(UtsConstants.MP_TASK_RUNNING);
//            taskProcessor.processTask();
//        } else {
        Map<String, String> taskParam = new HashMap<>();
        taskParam.put("capacityResourceId", task.getCapacityresourceid());
        taskParam.put("drivingMissionName", task.getDrivingmissionname());
        taskParam.put("targetParkPointId", task.getTargetparkpointid());
        taskParam.put("arrivedRange", "-1");
        DevResponse response = deviceRequestService.post(taskParam, createAndRunWithTargetParkPoint, DevResponse.class);
        log.info("创建移动平台任务返回的信息：" + JSON.toJSONString(response));
        if (!response.getStatus()) {
            log.error("移动平台前往接驳点失败！");
            return;
        }
        MPTaskCreateResponse mpTaskCreateResponse = BeanUtil.objectTobean(response.getData(), MPTaskCreateResponse.class);
        task.setDrivingmissionid(mpTaskCreateResponse.getDrivingMissionId());
        task.setParkpointnum(mpTaskCreateResponse.getParkPointNum());
        task.setCapacityresourceobjectid(mpTaskCreateResponse.getCapacityResourceObjectId());
        task.setDockname(mpTaskCreateResponse.getDockName());
        task.setFinishtime(new Date());
        task.setStatus(UtsConstants.MP_TASK_SUCCESS);
//        }
    }
}
