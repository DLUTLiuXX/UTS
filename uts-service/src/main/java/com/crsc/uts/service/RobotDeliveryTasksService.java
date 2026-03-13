package com.crsc.uts.service;

import com.alibaba.fastjson.JSON;
import com.crsc.uts.bean.mp.*;
import com.crsc.uts.common.BeanUtil;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.DeviceRequestService;
import com.crsc.uts.common.RobotRequestService;
import com.crsc.uts.entity.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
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
public class RobotDeliveryTasksService {

    @Value("${uts-robot.createAndRunWithTargetRobotDeliveryTask}")
    private String createAndRunWithTargetRobotDeliveryTask;

    @Value("${uts-robot.againTrgetRobotDeliveryTask}")
    private String againTrgetRobotDeliveryTask;


    @Value("${uts-robot.executeRobotDeliveryTask}")
    private String executeRobotDeliveryTask;

    @Autowired
    private RobotRequestService robotRequestService;

    @Qualifier("utsRobotDeliveryTasksServiceImpl")
    @Autowired
    private IUtsRobotDeliveryTasksService utsRobotDeliveryTasksService;

    @Qualifier("utsRobotDeviceServiceImpl")
    @Autowired
    private IUtsRobotDeviceService utsRobotDeviceService;

    @Qualifier("utsRobotOrderServiceImpl")
    @Autowired
    private IUtsRobotOrderService utsRobotOrderService;


    /**
     * 创建移动平台任务
     * @param task
     */
    public boolean createAndRunWithTargetRobotDeliveryTsak(UtsRobotDeliveryTasks task){
        log.info("创建移动平台任务信息"+task.toString());
        RobotResponse Taskresponse = robotRequestService.post(BeanUtil.beanToMap(task), createAndRunWithTargetRobotDeliveryTask, RobotResponse.class);
        if (!(Taskresponse.getCode() == 200)){
            log.error("创建机器人任务:"+Taskresponse.getMsg());
            return false;
        }
        log.info("创建机器人任务返回的信息：" + JSON.toJSONString(Taskresponse.getData()));
        RDTaskCreateResponse rdTaskCreateResponse = BeanUtil.objectTobean(Taskresponse.getData(), RDTaskCreateResponse.class);
        task.setOutTaskId(rdTaskCreateResponse.getOutTaskId());
        task.setDeviceId(rdTaskCreateResponse.getDeviceId());
        task.setLockerId(rdTaskCreateResponse.getLockerId());
        utsRobotDeliveryTasksService.saveOrUpdate(task);

        log.info("立即执行");
        Map<String,String> executeParam = new HashMap<>();
        executeParam.put("storeId",task.getStoreId());
        executeParam.put("deviceId",task.getDeviceId());
        RobotResponse executeResponse = robotRequestService.put(executeParam, executeRobotDeliveryTask, RobotResponse.class);
        if (!(executeResponse.getCode() == 200)){
            log.error("立即执行错误："+executeResponse.getMsg());
            return false;
        }
        log.info("立即执行返回结果："+JSON.toJSONString(executeResponse.getData()));
        return true;
    }

    /**
     * 通过订单创建任务
     * @param order
     */
    public boolean createAndRunWithTargetRobotDeliveryOrder(UtsRobotOrder order) {
        int maxRetries = 3;
        int retryInterval = 5000; // 5秒
        int retryCount = 0;
        boolean ifSuccess = false;
        UtsRobotDeliveryTasks task = null;
        
        while (retryCount < maxRetries && !ifSuccess) {
            task = BeanUtil.objectTobean(BeanUtil.beanToMap(order),UtsRobotDeliveryTasks.class);
            ifSuccess = createAndRunWithTargetRobotDeliveryTsak(task);
            
            if (!ifSuccess) {
                retryCount++;
                if (retryCount < maxRetries) {
                    log.info("任务执行失败，开始第" + retryCount + "次重试，间隔" + retryInterval / 1000 + "秒");
                    try {
                        Thread.sleep(retryInterval);
                    } catch (InterruptedException e) {
                        log.error("重试等待被中断", e);
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }
        if(ifSuccess && task != null)
        {
            utsRobotDeliveryTasksService.saveOrUpdate(task);
            order.setDeviceId(task.getDeviceId());
            order.setLockerId(task.getLockerId());
            utsRobotOrderService.saveOrUpdate(order);
            return true;
        }
        else
        {
            log.error("任务执行失败，已达到最大重试次数：" + maxRetries);
            return false;
        }

    }
    /**
     * 机器人重新配送
     */
    public boolean runDeliveryTsakAgain(String storeId,String deviceId,String outTaskId) {

        log.info("机器人重新配送，storeId={}, deviceId={}, outTaskId={}", storeId, deviceId, outTaskId);
        
        UtsRobotOrder order = utsRobotOrderService.getOne(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UtsRobotOrder>().eq("out_task_id", outTaskId)
        );
        if (order == null) {
            log.error("未找到对应的订单，outTaskId={}", outTaskId);
            return false;
        }
        UtsRobotDeliveryTasks task = utsRobotDeliveryTasksService.getOne(
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UtsRobotDeliveryTasks>().eq("out_task_id", outTaskId)
        );
        if (task == null) {
            log.error("未找到对应的任务，outTaskId={}", outTaskId);
            return false;
        }

        log.info("重新配送，订单信息：{}，任务信息：{}", order.toString(), task.toString());
        Map<String,String> againParam = new HashMap<>();
        againParam.put("storeId", storeId);
        againParam.put("deviceId", deviceId);
        againParam.put("outTaskId", outTaskId);

        RobotResponse Taskresponse = robotRequestService.post(againParam, againTrgetRobotDeliveryTask, RobotResponse.class);
        if (!(Taskresponse.getCode() == 200)){
            log.error("创建重新配送失败："+Taskresponse.getMsg());
            return false;
        }
        log.info("创建重新配送返回的信息：" + JSON.toJSONString(Taskresponse.getData()));
        RDTaskCreateResponse rdTaskCreateResponse = BeanUtil.objectTobean(Taskresponse.getData(), RDTaskCreateResponse.class);
        
        task.setOutTaskId(rdTaskCreateResponse.getOutTaskId());
        task.setDeviceId(rdTaskCreateResponse.getDeviceId());
        task.setLockerId(rdTaskCreateResponse.getLockerId());
        utsRobotDeliveryTasksService.saveOrUpdate(task);
        
        order.setOutTaskId(rdTaskCreateResponse.getOutTaskId());
        order.setDeviceId(rdTaskCreateResponse.getDeviceId());
        order.setLockerId(rdTaskCreateResponse.getLockerId());
        utsRobotOrderService.saveOrUpdate(order);

        // 接口调用成功，立即返回结果
        log.info("重新配送任务创建成功，outTaskId={}", rdTaskCreateResponse.getOutTaskId());
        
        // 创建独立线程处理设备空闲检查和任务执行
        new Thread(() -> {
            try {
                checkDeviceIdleAndExecute(storeId, rdTaskCreateResponse.getDeviceId());
            } catch (Exception e) {
                log.error("处理设备空闲检查和任务执行时发生异常", e);
            }
        }).start();
        
        return true;
    }
    
    /**
     * 检查设备空闲并执行任务
     * @param storeId 店铺ID
     * @param deviceId 设备ID
     */
    private void checkDeviceIdleAndExecute(String storeId, String deviceId) {
        // 检查设备是否空闲，非空闲则每1分钟查看一次，直到超过半小时
        boolean deviceIdle = false;
        int checkCount = 0;
        int maxCheckCount = 30; // 最多检查30次，每次1分钟，共30分钟
        
        while (!deviceIdle && checkCount < maxCheckCount) {
            // 获取设备状态
            UtsRobotDevice device = utsRobotDeviceService.getOne(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UtsRobotDevice>().eq("device_id", deviceId)
            );
            
            if (device != null && "true".equals(device.getIsIdle())) {
                deviceIdle = true;
                log.info("设备 {} 已空闲，开始执行任务", deviceId);
            } else {
                checkCount++;
                if (checkCount < maxCheckCount) {
                    log.info("设备 {} 非空闲，第 {} 次检查，等待1分钟后再次检查", deviceId, checkCount);
                    try {
                        Thread.sleep(60000); // 等待1分钟
                    } catch (InterruptedException e) {
                        log.error("等待被中断", e);
                        Thread.currentThread().interrupt();
                        return;
                    }
                } else {
                    log.error("设备 {} 超过半小时仍未空闲，任务执行失败", deviceId);
                    return;
                }
            }
        }

        if (deviceIdle) {
            log.info("重新配送立即执行");
            Map<String,String> executeParam = new HashMap<>();
            executeParam.put("storeId", storeId);
            executeParam.put("deviceId", deviceId);
            RobotResponse executeResponse = robotRequestService.put(executeParam, executeRobotDeliveryTask, RobotResponse.class);
            if (!(executeResponse.getCode() == 200)){
                log.error("重新配送立即执行错误："+executeResponse.getMsg());
            } else {
                log.info("重新配送立即执行返回结果："+JSON.toJSONString(executeResponse.getData()));
            }
        }
    }

    /**
     * 查看机器人非离线、空闲、非急停的数量
     * @return true if there are available robots, false otherwise
     */
    public int robotAvailable() {
        List<UtsRobotDevice> robotDevices = utsRobotDeviceService.list();
        int availableCount = 0;
        
        for (UtsRobotDevice device : robotDevices) {
            // 筛选条件：非离线、空闲、非急停
            if ("false".equals(device.getIsOffline()) && "true".equals(device.getIsIdle()) && "false".equals(device.getIsEmergentStop())) {
                availableCount++;
            }
        }
        
        log.info("可用机器人数量：" + availableCount);
        return availableCount;
    }
}
