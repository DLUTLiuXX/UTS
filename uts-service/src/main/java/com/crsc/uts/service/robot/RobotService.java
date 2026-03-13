package com.crsc.uts.service.robot;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.crsc.uts.bean.robot.*;
import com.crsc.uts.common.BeanUtil;
import com.crsc.uts.common.DateTimeUtil;
import com.crsc.uts.common.RobotRequestService;
import com.crsc.uts.entity.UtsRobotDeliveryTasks;
import com.crsc.uts.entity.UtsRobotDevice;
import com.crsc.uts.entity.UtsRobotOrder;
import com.crsc.uts.service.IUtsRobotDeliveryTasksService;
import com.crsc.uts.service.IUtsRobotDeviceService;
import com.crsc.uts.service.IUtsRobotOrderService;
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
public class RobotService {
    // 任务状态翻译映射
    private static final Map<String, String> STATUS_TRANSLATION = new HashMap<>();
    // 任务状态分类映射（映射到数字类别字符串）
    private static final Map<String, String> STATUS_CATEGORY_MAP = new HashMap<>();

    static {
        // 状态翻译映射
        STATUS_TRANSLATION.put("PENDING", "等待运行，运行条件未满足，比如未放货或者无机器人");
        STATUS_TRANSLATION.put("CREATE_DEPOSITING", "配送任务初始放货物中");
        STATUS_TRANSLATION.put("CREATED", "任务创建能完成");
        STATUS_TRANSLATION.put("SHIPMENT_START", "开始配送任务");
        STATUS_TRANSLATION.put("SHIPMENT_MOVING", "配送任务或取件完成后的配送过程, 向配送点移动中");
        STATUS_TRANSLATION.put("SHIPMENT_ARRIVE", "配送任务或取件完成后的配送过程, 到达配送点");
        STATUS_TRANSLATION.put("SHIPMENT_WITHDRAWING", "配送任务或取件完成后的配送过程, 等待取出货物");
        STATUS_TRANSLATION.put("PICKUP_START", "开始取货任务");
        STATUS_TRANSLATION.put("PICKUP_MOVING", "取货任务, 向取货点移动中");
        STATUS_TRANSLATION.put("PICKUP_ARRIVE", "取货任务, 到达取货点");
        STATUS_TRANSLATION.put("PICKUP_DEPOSITING", "取货任务, 等待放入物品");
        STATUS_TRANSLATION.put("PICKUP_FINISH", "取货任务, 取货环节结束");
        STATUS_TRANSLATION.put("PICKUP_END_OPENING", "取货任务, 未关门, 不会继续执行配送");
        STATUS_TRANSLATION.put("SUCCESS", "任务完成");
        STATUS_TRANSLATION.put("FAILED", "任务失败");
        STATUS_TRANSLATION.put("CANCELLED", "任务取消");
        STATUS_TRANSLATION.put("SUCCESS_KEEP_GOODS", "任务结束, 但配送流程未取出物品");
        STATUS_TRANSLATION.put("SUCCESS_NOT_PUTIN", "任务结束, 但取货流程未放入物品");
        STATUS_TRANSLATION.put("CHASSIS_ACTIONS", "其他未归类机器人动作");
        STATUS_TRANSLATION.put("SHUTTLE_START", "接驳流程开始");
        STATUS_TRANSLATION.put("SHUTTLE_MOVING_STANDBY", "向接驳待命点移动中");
        STATUS_TRANSLATION.put("SHUTTLE_ARRIVE_STANDBY", "到达接驳待命点");
        STATUS_TRANSLATION.put("SHUTTLE_MOVING_PUT_DOWN", "向接驳挂载点卸载上舱中");
        STATUS_TRANSLATION.put("SHUTTLE_ALREADY_PUT_DOWN", "完成向接驳挂载点卸载上舱, 机器人(底盘)离开车体(完成卸载后延迟5s发出该状态回调)");
        STATUS_TRANSLATION.put("SHUTTLE_FINISH_PUT_DOWN", "完成向接驳挂载点卸载上舱, 且机器人已回到安全区域");
        STATUS_TRANSLATION.put("SHUTTLE_MOVING_TAKE_UP", "从接驳挂载点接取上舱中");
        STATUS_TRANSLATION.put("SHUTTLE_ALREADY_TAKE_UP", "完成从接驳挂载点接取上舱, 且机器人到达待命点附近");
        STATUS_TRANSLATION.put("SHUTTLE_FINISH_TAKE_UP", "完成从接驳挂载点接取上舱, 且机器人已回到安全区域");
        STATUS_TRANSLATION.put("UNKNOWN", "其他归类任务状态");

        // 状态分类映射（0:已创建, 1:进行中, 2:已完成, 3:已取消, 4:异常, 5:等待投递）
        STATUS_CATEGORY_MAP.put("CREATE_DEPOSITING", "0");
        STATUS_CATEGORY_MAP.put("CREATED", "0");
        STATUS_CATEGORY_MAP.put("SHIPMENT_START", "1");
        STATUS_CATEGORY_MAP.put("SHIPMENT_MOVING", "1");
        STATUS_CATEGORY_MAP.put("SHIPMENT_ARRIVE", "1");
        STATUS_CATEGORY_MAP.put("SHIPMENT_WITHDRAWING", "1");
        STATUS_CATEGORY_MAP.put("PICKUP_START", "1");
        STATUS_CATEGORY_MAP.put("PICKUP_MOVING", "1");
        STATUS_CATEGORY_MAP.put("PICKUP_ARRIVE", "1");
        STATUS_CATEGORY_MAP.put("PICKUP_DEPOSITING", "1");
        STATUS_CATEGORY_MAP.put("PICKUP_FINISH", "1");
        STATUS_CATEGORY_MAP.put("CHASSIS_ACTIONS", "1");
        STATUS_CATEGORY_MAP.put("SHUTTLE_START", "1");
        STATUS_CATEGORY_MAP.put("SHUTTLE_MOVING_STANDBY", "1");
        STATUS_CATEGORY_MAP.put("SHUTTLE_ARRIVE_STANDBY", "1");
        STATUS_CATEGORY_MAP.put("SHUTTLE_MOVING_PUT_DOWN", "1");
        STATUS_CATEGORY_MAP.put("SHUTTLE_ALREADY_PUT_DOWN", "1");
        STATUS_CATEGORY_MAP.put("SHUTTLE_FINISH_PUT_DOWN", "1");
        STATUS_CATEGORY_MAP.put("SHUTTLE_MOVING_TAKE_UP", "1");
        STATUS_CATEGORY_MAP.put("SHUTTLE_ALREADY_TAKE_UP", "1");
        STATUS_CATEGORY_MAP.put("SHUTTLE_FINISH_TAKE_UP", "1");
        STATUS_CATEGORY_MAP.put("SUCCESS", "2");
        STATUS_CATEGORY_MAP.put("CANCELLED", "3");
        STATUS_CATEGORY_MAP.put("FAILED", "4");
        STATUS_CATEGORY_MAP.put("PICKUP_END_OPENING", "4");
        STATUS_CATEGORY_MAP.put("UNKNOWN", "4");
        STATUS_CATEGORY_MAP.put("PENDING", "5");
        STATUS_CATEGORY_MAP.put("SUCCESS_KEEP_GOODS", "6");
        STATUS_CATEGORY_MAP.put("SUCCESS_NOT_PUTIN", "7");
    }

    @Value("${uts-robot.deviceList}")
    private String deviceList;
    @Value("${uts-robot.deviceStatus}")
    private String deviceStatus;
    @Value("${uts-robot.taskStatus}")
    private String taskStatus;
    @Value("${uts-robot.storeId}")
    private String storeId;
    @Autowired
    private RobotRequestService robotRequestService;
    @Qualifier("utsRobotDeviceServiceImpl")
    @Autowired
    private IUtsRobotDeviceService utsRobotDeviceService;
    @Qualifier("utsRobotOrderServiceImpl")
    @Autowired
    private IUtsRobotOrderService utsRobotOrderService;
    @Autowired
    private RobotUpdateService robotUpdateService;
    @Qualifier("utsRobotDeliveryTasksServiceImpl")
    @Autowired
    private IUtsRobotDeliveryTasksService utsRobotDeliveryTasksService;
    private boolean inited = false;


    /**
     * 同步机器人设备信息
     */
    @Scheduled(fixedRate = DateTimeUtil.SECOND * 15)
    public void syncDeviceList() throws InterruptedException {
        Map<String, Object> requestParams = new HashMap<>();
        requestParams.put("current", 1);
        requestParams.put("pageSize", 1000);
        requestParams.put("storeId", storeId);
        RobotResponse robotResponse = robotRequestService.get(deviceList, requestParams, RobotResponse.class);
        log.debug("获取到机器人平台设备列表信息：" + JSON.toJSONString(robotResponse));

        if (robotResponse.getCode() != 200) {
            log.error("同步机器人设备信息_获取机器人平台设备列表信息失败");
            return;
        }
        Object data = robotResponse.getData();
        RobotPage robotPage = BeanUtil.objectTobean(data, RobotPage.class);
        if (robotPage.getTotal() > 0) {
            robotPage.getList().forEach(element -> {
                RobotDeviceInfo robotDeviceInfo = BeanUtil.objectTobean(element, RobotDeviceInfo.class);
                UtsRobotDevice utsRobotDevice = BeanUtil.beanCopy(robotDeviceInfo, UtsRobotDevice.class);
                utsRobotDevice.setId(utsRobotDevice.getDeviceId());
                String deviceId = utsRobotDevice.getDeviceId();
                Map<String, Object> statusRequestParams = new HashMap<>();
                statusRequestParams.put("deviceId", deviceId);
                RobotResponse statusResponse = robotRequestService.get(deviceStatus, statusRequestParams, RobotResponse.class);
                log.debug("获取到机器人状态信息：" + JSON.toJSONString(statusResponse));
                if (statusResponse.getCode() != 200) {
                    return;
                }
                if (statusResponse.getData() == null) {
                    return;
                }
                RobotDeviceStatus robotDeviceStatus = BeanUtil.objectTobean(statusResponse.getData(), RobotDeviceStatus.class);
                RobotStatusInfo statusInfo = robotDeviceStatus.getDeviceStatus();
                utsRobotDevice.setFloor(statusInfo.getFloor());
                utsRobotDevice.setLockers(JSON.toJSONString(statusInfo.getLockers()));
                utsRobotDevice.setIsCharging(String.valueOf(statusInfo.getIsCharging()));
                utsRobotDevice.setIsIdle(String.valueOf(statusInfo.getIsIdle()));
                utsRobotDevice.setIsOffline(String.valueOf(statusInfo.getIsOffline()));
                utsRobotDevice.setCurrentPositionMarker(statusInfo.getCurrentPositionMarker());
                utsRobotDevice.setIsEmergentStop(String.valueOf(statusInfo.getIsEmergentStop()));
                utsRobotDevice.setPowerPercent(statusInfo.getPowerPercent());
                utsRobotDevice.setRelevanceId(statusInfo.getRelevanceId());
                utsRobotDevice.setRelevanceKey(statusInfo.getRelevanceKey());
                utsRobotDevice.setUpdated(new Date(Long.parseLong(statusInfo.getUpdated())));
                utsRobotDevice.setMaxGrid(robotDeviceStatus.getDeviceInfo().getMaxGrid());
                utsRobotDeviceService.saveOrUpdate(utsRobotDevice);
                log.debug("更新机器人设备信息成功：deviceId={}", utsRobotDevice.getDeviceId());
            });
        }
    }


    /**
     * 定时调用接口查看机器人任务信息
     */
    @Scheduled(fixedRate = DateTimeUtil.MINUTE)
    public void syncTaskList() throws InterruptedException {
        if (!inited) {
            Thread.sleep(DateTimeUtil.SECOND * 3);
        }
        try {
            robotUpdateService.utsRobotDeliveryTasksUpdate();
        } catch (Exception e) {
            log.error("同步机器人状态-任务表-失败", e);
        }
        try {
            robotUpdateService.utsRobotOrderUpdate();
        } catch (Exception e) {
            log.error("同步机器人状态-订单表-失败", e);
        }
        inited = true;
    }

    /**
     * 修改机器人订单、任务的超时状态
     */
    @Scheduled(fixedRate = DateTimeUtil.MINUTE)
    public void utsRobotTasksSimpleStateCheck() throws InterruptedException {
        // 更新utsRobotDeliveryTasks的状态，只获取状态为0:已创建, 1:进行中,5:等待投递的数据
        List<UtsRobotDeliveryTasks> DeliveryTasksList = utsRobotDeliveryTasksService.list(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UtsRobotDeliveryTasks>()
                        .in("simple_state", "0", "1", "5")
        );
        for (UtsRobotDeliveryTasks task : DeliveryTasksList) {
            if (robotUpdateService.isTimeout(task.getCreateTime())) {
                // 超过2小时，设置为异常状态
                task.setSimpleState("4");
                task.setCausation("订单超时：距离创建时间超过2小时");
                utsRobotDeliveryTasksService.saveOrUpdate(task);
                log.debug("订单超时，设置为异常状态：outTaskId={}", task.getOutTaskId());
            }
        }

        // 更新utsRobotOrder的状态，只获取状态为0:已创建, 1:进行中,5:等待投递的数据
        List<UtsRobotOrder> robotOrderList = utsRobotOrderService.list(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UtsRobotOrder>()
                        .in("simple_state", "0", "1", "5")
        );

        for (UtsRobotOrder task : robotOrderList) {
            if (robotUpdateService.isTimeout(task.getCreateTime())) {
                // 超过2小时，设置为异常状态
                task.setSimpleState("4");
                task.setCausation("订单超时：距离创建时间超过2小时");
                utsRobotOrderService.saveOrUpdate(task);
                log.debug("订单超时，设置为异常状态：outTaskId={}", task.getOutTaskId());
            }
        }
    }



}
