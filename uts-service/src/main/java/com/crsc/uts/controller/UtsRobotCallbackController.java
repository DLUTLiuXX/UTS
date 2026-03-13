package com.crsc.uts.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.crsc.uts.bean.business.BusinessTask;
import com.crsc.uts.bean.business.BusinessTaskStep;
import com.crsc.uts.bean.mp.StoragePosition;
import com.crsc.uts.bean.robot.RobotResponse;
import com.crsc.uts.bean.robot.RobotView;
import com.crsc.uts.common.BeanUtil;
import com.crsc.uts.common.UtsConstants;
import com.crsc.uts.entity.UtsRobotDeliveryTasks;
import com.crsc.uts.entity.UtsRobotOrder;
import com.crsc.uts.service.IUtsRobotDeliveryTasksService;
import com.crsc.uts.service.IUtsRobotOrderService;
import com.crsc.uts.service.TaskProcessor;
import com.crsc.uts.service.robot.RobotUpdateService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Date;
import java.util.Objects;
import java.util.UUID;

import static com.crsc.uts.common.UtsConstants.POSITION_ORDER;

/**
 * @author chenliangming
 * @description 小车（机器人）平台产生事件时，回调任务调度平台的接口入口
 */
@RestController
@RequestMapping("/robot")
@Slf4j
@EnableScheduling
public class UtsRobotCallbackController {
    @Autowired
    private TaskProcessor taskProcessor;
    @Autowired
    private UtsRobotViewWsServer utsRobotViewWsServer;
    @Autowired
    private RobotUpdateService robotUpdateService;

    @Qualifier("utsRobotDeliveryTasksServiceImpl")
    @Autowired
    private IUtsRobotDeliveryTasksService utsRobotDeliveryTasksService;

    @Qualifier("utsRobotOrderServiceImpl")
    @Autowired
    private IUtsRobotOrderService utsRobotOrderService;

    @PostMapping(value = "/callback")
    public RobotResponse callBack(@RequestBody Object object) throws InterruptedException {
        RobotResponse robotResponse = new RobotResponse(UUID.randomUUID().toString().replace("-", ""), 200, "操作成功", null);
        log.info("接收到机器人平台回调数据json：" + JSON.toJSONString(object));
        JSONObject callback = JSON.parseObject(JSON.toJSONString(object));
        JSONObject taskInfo = callback.getJSONObject("taskInfo");
        /*更新订单状态至数据库*/
        try {
            String outTaskId = taskInfo.getString("outTaskId");
            String status = taskInfo.getString("status");
            // 调用 RobotUpdateService 中的方法更新状态
            robotUpdateService.updateTaskAndOrderStatus(status, outTaskId);
        } catch (Exception e) {
            log.error("更新机器人订单状态至数据库时发生错误: " + e.getMessage());
        }
        if (taskInfo == null) {
            log.warn("没有任务信息，忽略");
            return robotResponse;
        }
        String status = taskInfo.getString("status");
        String deviceId = taskInfo.getString("deviceId");
        String taskType = taskInfo.getString("taskType");

        // 开始取货任务或者开始配送任务时，向前端发送配送机器人信息
        if (status.equals("PICKUP_START") || status.equals("SHIPMENT_START")) {
            //机器人创建任务信息发送至前端
            RobotView robotView = new RobotView();
            robotView.setDeviceId(taskInfo.getString("deviceId"));
            robotView.setOutTaskId(taskInfo.getString("outTaskId"));
            robotView.setStatus(status);
            utsRobotViewWsServer.sendAllMessage(JSON.toJSONString(BeanUtil.beanToMap(robotView)));
            log.info("发送给前端的小车设备信息，机器人状态：status;发送内容：" + JSON.toJSONString(BeanUtil.beanToMap(robotView)));
        }

        BusinessTask businessTask = taskProcessor.getTaskInfo();
        if (businessTask == null) {
            log.warn("目前没有正在进行的任务，忽略");
            return robotResponse;
        }
        if (!UtsConstants.deviceIds.contains(deviceId)) {
            return robotResponse;
        }
        // 3.调度底盘送上舱到大车挂载完成
        if (taskType.equals("SHUTTLE")
                && status.equals("SHUTTLE_START")
                && businessTask.getTaskStep() == BusinessTaskStep.STEP_3) {
//            StoragePosition storagePosition = businessTask.getStorages().get(businessTask.getPutStorageOnNum());
//            taskProcessor.updateTaskinfoCacheDb(businessTask, "调度底盘送上舱【" + storagePosition.getStorage() + "】到大车挂载点【" + POSITION_ORDER.get(businessTask.getPutStorageOnNum()) + "】，挂载完成");
            businessTask.setPutStorageOnNum(businessTask.getPutStorageOnNum() + 1);
            // 当需要的所有货仓都送到大车上后，再触发后续任务
//            if (Objects.equals(businessTask.getPutStorageOnNum(), businessTask.getNeedStorageCount())) {
//                businessTask.setTaskStep(BusinessTaskStep.STEP_4);
//            }
            if (businessTask.getPutStorageOnNum() < businessTask.getNeedStorageCount()) {
                taskProcessor.updateTaskInfo(businessTask);
                taskProcessor.processTask();
            }
            return robotResponse;
        }
        // 3.调度底盘送上舱到大车挂载完成
        if (taskType.equals("SHUTTLE")
                && status.equals("SHUTTLE_FINISH_PUT_DOWN")
                && businessTask.getTaskStep() == BusinessTaskStep.STEP_3) {
            StoragePosition storagePosition = businessTask.getStorages().get(businessTask.getPutStorageOnFinishNum());
            taskProcessor.updateTaskinfoCacheDb(businessTask, "调度底盘送上舱【" + storagePosition.getStorage() + "】到大车挂载点【" + POSITION_ORDER.get(businessTask.getPutStorageOnFinishNum()) + "】，挂载完成");
            businessTask.setPutStorageOnFinishNum(businessTask.getPutStorageOnFinishNum() + 1);
            taskProcessor.updateTaskInfo(businessTask);
            // 当需要的所有货仓都送到大车上后，再触发后续任务
            if (Objects.equals(businessTask.getPutStorageOnFinishNum(), businessTask.getNeedStorageCount())) {
                businessTask.setTaskStep(BusinessTaskStep.STEP_4);
                taskProcessor.processTask();
            }

            return robotResponse;
        }
        // 7.等待投递货物，收到投递信息
        if (taskType.equals("SHIPMENT")
                && status.equals("CREATED")
                && businessTask.getTaskStep() == BusinessTaskStep.STEP_7_1) {
            businessTask.setLastDeliverTime(System.currentTimeMillis());
            businessTask.setGoodsCount(businessTask.getGoodsCount() + 1);
            taskProcessor.updateTaskinfoCacheDb(businessTask, "当前货物投递数量：" + businessTask.getGoodsCount());
            insertRobotOrder(taskInfo);//将大车创建的小车订单信息添加入小车订单信息表
            return robotResponse;
        }


        // 10.调度底盘从大车接取上舱完成
        if (taskType.equals("SHUTTLE")
                && status.equals("SHUTTLE_MOVING_TAKE_UP")
                && businessTask.getTaskStep() == BusinessTaskStep.STEP_10) {
//            StoragePosition storagePosition = businessTask.getStorages().get(businessTask.getTakeStorageDownNum());
//            taskProcessor.updateTaskinfoCacheDb(businessTask, "调度底盘从移动平台挂载点【" + storagePosition.getPosition() + "】接取货仓【" + POSITION_ORDER.get(businessTask.getTakeStorageDownNum()) + "】完成");
            businessTask.setTakeStorageDownNum(businessTask.getTakeStorageDownNum() + 1);
//            if (Objects.equals(businessTask.getTakeStorageDownNum(), businessTask.getNeedStorageCount())) {
//                businessTask.setTaskStep(BusinessTaskStep.STEP_11);
//            }
            if (businessTask.getTakeStorageDownNum() < businessTask.getNeedStorageCount()) {
                taskProcessor.updateTaskInfo(businessTask);
                taskProcessor.processTask();
            }
            return robotResponse;
        }
        // 10.调度底盘从大车接取上舱完成
        if (taskType.equals("SHUTTLE")
                && status.equals("SHUTTLE_FINISH_TAKE_UP")
                && businessTask.getTaskStep() == BusinessTaskStep.STEP_10) {
            StoragePosition storagePosition = businessTask.getStorages().get(businessTask.getTakeStorageDownFinishNum());
            taskProcessor.updateTaskinfoCacheDb(businessTask, "调度底盘从移动平台挂载点【" + POSITION_ORDER.get(businessTask.getTakeStorageDownFinishNum()) + "】接取货仓【" + storagePosition.getStorage() + "】完成");
            businessTask.setTakeStorageDownFinishNum(businessTask.getTakeStorageDownFinishNum() + 1);
            taskProcessor.updateTaskInfo(businessTask);
            if (Objects.equals(businessTask.getTakeStorageDownFinishNum(), businessTask.getNeedStorageCount())) {
                businessTask.setTaskStep(BusinessTaskStep.STEP_11);
                taskProcessor.processTask();
            }
            return robotResponse;
        }

        return robotResponse;
    }

    //将大车创建的小车订单信息添加入小车订单信息表
    private void insertRobotOrder(JSONObject taskInfo) {
        // 创建并保存任务信息到uts_robot_delivery_tasks表
        UtsRobotDeliveryTasks deliveryTask = new UtsRobotDeliveryTasks();
        deliveryTask.setId(UUID.randomUUID().toString());
        deliveryTask.setStoreId(taskInfo.getString("storeId"));
        deliveryTask.setOutTaskId(taskInfo.getString("outTaskId"));
        deliveryTask.setTarget(taskInfo.getString("target"));
        deliveryTask.setPhone(taskInfo.getString("phone"));
        deliveryTask.setDeviceId(taskInfo.getString("deviceId"));
        deliveryTask.setLockerId(taskInfo.getString("lockerId"));
        deliveryTask.setWithdrawPinCode(taskInfo.getString("withdrawPinCode"));
        //via
        //via_phone
        //deposit_pin_code
        deliveryTask.setAttach("mp创建订单");
        //allow_random_code
        deliveryTask.setWaitOpenLockerTimeout(90);
        deliveryTask.setStatus(taskInfo.getString("status"));
        deliveryTask.setCreateTime(new Date());
        deliveryTask.setUpdateTime(new Date());
        //detail
        deliveryTask.setSimpleState("1");
        deliveryTask.setCreateBy("system");
        //causation
        try {
            utsRobotDeliveryTasksService.save(deliveryTask);
            log.info("成功将投递信息加入uts_robot_delivery_tasks表，outTaskId={}", taskInfo.getString("outTaskId"));
        } catch (Exception e) {
            log.error("保存投递信息到uts_robot_delivery_tasks表失败：" + e.getMessage());
        }

        // 同时更新uts_robot_order表
        UtsRobotOrder robotOrder = new UtsRobotOrder();
        robotOrder.setId(UUID.randomUUID().toString());
        robotOrder.setStoreId(taskInfo.getString("storeId"));
        robotOrder.setOutTaskId(taskInfo.getString("outTaskId"));
        robotOrder.setTarget(taskInfo.getString("target"));
        robotOrder.setPhone(taskInfo.getString("phone"));
        robotOrder.setDeviceId(taskInfo.getString("deviceId"));
        robotOrder.setLockerId(taskInfo.getString("lockerId"));
        robotOrder.setWithdrawPinCode(taskInfo.getString("withdrawPinCode"));
        robotOrder.setAttach("mp创建订单");
        robotOrder.setWaitOpenLockerTimeout(90);
        robotOrder.setStatus(taskInfo.getString("status"));
        robotOrder.setCreateTime(new Date());
        robotOrder.setUpdateTime(new Date());
        robotOrder.setSimpleState("1");
        robotOrder.setCreateBy("system");
        try {
            utsRobotOrderService.save(robotOrder);
            log.info("成功将订单信息加入uts_robot_order表，outTaskId={}", taskInfo.getString("outTaskId"));
        } catch (Exception e) {
            log.error("保存订单信息到uts_robot_order表失败：" + e.getMessage());
        }
    }


    /**
     * 检测货物投递时间，3分钟内未投递新的货物，则车辆起步送货
     */
//    @Scheduled(fixedRate = DateTimeUtil.SECOND * 20)
//    public void deliveryDone() {
//        BusinessTask taskInfo = taskProcessor.getTaskInfo();
//        if (taskInfo == null || taskInfo.getLastDeliverTime() <= 1700000000000L) {
//            return;
//        }
//        if (taskInfo.getTaskStep() != BusinessTaskStep.STEP_7) {
//            return;
//        }
//        if (taskInfo.getTargetLockerCount() == taskInfo.getGoodsCount()) {
//            taskInfo.setTaskStep(BusinessTaskStep.STEP_8);
//            taskProcessor.updateTaskinfoCacheDb(taskInfo, "货物投递完成");
//            taskProcessor.processTask();
//            return;
//        }
//        if (System.currentTimeMillis() - taskInfo.getLastDeliverTime() < DateTimeUtil.MINUTE * 3) {
//            taskProcessor.updateTaskinfoCacheDb(taskInfo, "等待投递货物，倒计时" + (DateTimeUtil.MINUTE * 3 - (System.currentTimeMillis() - taskInfo.getLastDeliverTime())) / 1000 + "秒");
//        } else {
//            taskInfo.setTaskStep(BusinessTaskStep.STEP_8);
//            taskProcessor.updateTaskinfoCacheDb(taskInfo, "等待投递货物，倒计时结束");
//            taskProcessor.processTask();
//        }
//    }

}
