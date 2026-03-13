package com.crsc.uts.service;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.crsc.uts.bean.business.BusinessTask;
import com.crsc.uts.bean.business.BusinessTaskStep;
import com.crsc.uts.bean.mp.DevResponse;
import com.crsc.uts.bean.mp.MPTaskCreateResponse;
import com.crsc.uts.bean.mp.StoragePosition;
import com.crsc.uts.bean.robot.RobotResponse;
import com.crsc.uts.common.*;
import com.crsc.uts.controller.UtsWsServer;
import com.crsc.uts.entity.UtsMpOrder;
import com.crsc.uts.entity.UtsTask;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.jeecg.common.util.RedisUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.*;

import static com.crsc.uts.common.UtsConstants.*;

/**
 * @author chenliangming
 * @description
 */
@Component
@Slf4j
@EnableScheduling
public class TaskProcessor {

    // 执行任务的移动平台ID，目前只有一辆车
    public static final String capacityresourceid = "2002941339276419073";

    // 接驳点
    public static final String transferPoint_ = "3";
    // 门外井盖
    public static final String outdoor_ = "2";
    // 充电桩
    public static final String chargingPile_ = "4";
    // 待命点
    public static final String standbyPoint_ = "1";


    // 移动平台-移动的接口

    @Value("${uts-device.createAndRunWithTargetParkPoint}")
    private String createAndRunWithTargetParkPoint;


    @Value("${uts-robot.storeId}")
    private String storeId;
    // 避免后端实例之间的干扰
    @Value("${uts-service.instance-id}")
    private String instanceId;
    // 小车-调度底盘从送上舱到移动平台挂载
    private static final String putXSN = "/api/v2/device/putXSTH";
    // 小车-调度底盘从移动平台接取上舱

    private static final String takeXSTH = "/api/v2/device/takeXSTH";

    private static volatile BusinessTask businessTaskGlobal;


    @Autowired
    private DeviceRequestService deviceRequestService;
    @Autowired
    private RobotRequestService robotRequestService;

    @Autowired
    private UtsWsServer utsWsServer;

    @Autowired
    @Qualifier("utsTaskServiceImpl")
    private IUtsTaskService utsTaskService;

    @Autowired
    @Qualifier("utsMpOrderServiceImpl")
    private IUtsMpOrderService utsMpOrderService;

    @Autowired
    private RedisUtil redisUtil;

    public BusinessTask getTaskInfo() {
        if (businessTaskGlobal != null) {
            return businessTaskGlobal;
        }
        Object taskInfoObj = redisUtil.get(UtsConstants.MP_TASK_PREFIX + instanceId + "-" + capacityresourceid);
        if (taskInfoObj != null) {
            BusinessTask businessTaskRedis = JSON.parseObject(taskInfoObj.toString(), BusinessTask.class);
            businessTaskGlobal = businessTaskRedis;
            return businessTaskRedis;
        }
        return null;
    }

    public void updateTaskInfo(BusinessTask businessTask) {
        if (businessTaskGlobal == null){
            businessTaskGlobal = businessTask;
        }
        String taskInfo = JSON.toJSONString(businessTask);
        redisUtil.set(UtsConstants.MP_TASK_PREFIX + instanceId + "-" + businessTask.getUtsTask().getCapacityresourceid(), taskInfo);
    }

    public void clearTaskInfo(String capacityresourceid) {
        businessTaskGlobal = null;
        redisUtil.del(UtsConstants.MP_TASK_PREFIX + instanceId + "-" + capacityresourceid);
    }

    public void processTask() {
        BusinessTask businessTask = getTaskInfo();
        if (businessTask == null) {
            log.warn("任务信息为空，拒绝执行！");
            return;
        }

        // 任务被中断
        if (UtsConstants.MP_TASK_SUSPEND.equals(businessTask.getUtsTask().getStatus())) {
            log.info("任务【{}】已被中断", businessTask.getUtsTask().getDrivingmissionname());
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】任务【" + businessTask.getUtsTask().getDrivingmissionname() + "】已被中断");
            updateTaskinfoCacheDb(businessTask, "任务【" + businessTask.getUtsTask().getDrivingmissionname() + "】已被中断");
            return;
        }

        log.info("正在执行任务：" + businessTask.getTaskStep().getDesc());
        if (!(businessTask.getTaskStep() == BusinessTaskStep.STEP_3 && businessTask.getPutStorageOnNum() != 0
                || businessTask.getTaskStep() == BusinessTaskStep.STEP_10 && businessTask.getTakeStorageDownNum() != 0
        )) {
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】正在执行任务：" + businessTask.getTaskStep().getDesc());
            updateTaskinfoCacheDb(businessTask, businessTask.getTaskStep().getDesc());
        }

        switch (businessTask.getTaskStep()) {
            case STEP_1:
                step_1(businessTask);
                break;
            case STEP_2:
                step_2(businessTask);
                break;
            case STEP_3:
                step_3(businessTask);
                break;
            case STEP_4:
                step_4(businessTask);
                break;
            case STEP_5:
                step_5(businessTask);
                break;
            case STEP_6:
                step_6(businessTask);
                break;
            case STEP_7:
                step_7(businessTask);
                break;
            case STEP_7_1:
                step_7_1(businessTask);
                break;
            case STEP_7_2:
                step_7_2(businessTask);
                break;
            case STEP_8:
                step_8(businessTask);
                break;
            case STEP_9:
                step_9(businessTask);
                break;
            case STEP_10:
                step_10(businessTask);
                break;
            case STEP_11:
                step_11(businessTask);
                break;
//            case STEP_12:
//                step_12(businessTask);
//                break;
            case STEP_13:
                step_13(businessTask);
                break;
        }
    }

    /**
     * 1.移动平台前往接驳点
     */
    @SneakyThrows
    private void step_1(BusinessTask businessTask) {
        UtsTask task = businessTask.getUtsTask();
        Map<String, String> taskParam = new HashMap<>();
        taskParam.put("capacityResourceId", task.getCapacityresourceid());
        taskParam.put("drivingMissionName", businessTask.getTaskStep().getDesc());
        taskParam.put("targetParkPointId", transferPoint);
        taskParam.put("arrivedRange", "-1");
        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(taskParam, createAndRunWithTargetParkPoint, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }
            log.info("创建移动平台任务返回的信息：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用移动平台创建任务接口失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }
        if (response == null || !response.getStatus()) {
            log.error("创建移动平台任务失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】创建移动平台任务失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "创建移动平台任务失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "移动平台故障");
            return;
        }
        updateMptaskinfoToCacheTask(businessTask, response, task);
    }

    /**
     * 将移动平台返回的任务信息更新到缓存
     *
     * @param businessTask
     * @param response
     * @param task
     */
    private void updateMptaskinfoToCacheTask(BusinessTask businessTask, DevResponse response, UtsTask task) {
        MPTaskCreateResponse mpTaskCreateResponse = BeanUtil.objectTobean(response.getData(), MPTaskCreateResponse.class);
        task.setDrivingmissionid(mpTaskCreateResponse.getDrivingMissionId());
        task.setParkpointnum(mpTaskCreateResponse.getParkPointNum());
        task.setCapacityresourceobjectid(mpTaskCreateResponse.getCapacityResourceObjectId());
        task.setDockname(mpTaskCreateResponse.getDockName());
        updateTaskInfo(businessTask);
        utsTaskService.saveOrUpdate(task);
    }

    /**
     * 2.移动平台升降机下降
     */
    @SneakyThrows
    private void step_2(BusinessTask businessTask) {
        Map<String, String> param = new HashMap<>();
        param.put("capacityResourceId", businessTask.getUtsTask().getCapacityresourceid());

        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(param, elevatorDecline, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机下降接口返回数据：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台升降机下降接口失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用移动平台升降机下降接口失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用移动平台升降机下降接口失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }
        if (response == null || !response.getStatus()) {
            log.error("移动平台升降机下降失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】移动平台升降机下降失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "移动平台升降机下降失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "移动平台故障");
            return;
        }
        // 查询移动平台升降机状态
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < DateTimeUtil.MINUTE) {
            try {
                response = deviceRequestService.post(param, elevatorState, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机查询接口返回数据：" + JSON.toJSONString(response));
            if (response.getStatus()) {
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(response.getData()));
                JSONArray elevatorStateList = jsonObject.getJSONArray("elevatorStateList");
                for (int i = 0; i < elevatorStateList.size(); i++) {
                    JSONObject object = elevatorStateList.getJSONObject(i);
                    String state = object.getString("elevatorState");
                    if ("ON_BOTTOM".equals(state)) {
                        businessTask.setTaskStep(BusinessTaskStep.STEP_3);
                        updateTaskInfo(businessTask);
                        processTask();
                        return;
                    }
                }
            }
            Thread.sleep(DateTimeUtil.SECOND * 2);
        }
    }

    /**
     * 3.调度底盘送上舱到移动平台挂载
     */
    private void step_3(BusinessTask businessTask) {
        StoragePosition storagePosition = businessTask.getStorages().get(businessTask.getPutStorageOnNum());
        Map<String, String> param = new HashMap<>();
        param.put("storeId", storeId);
        param.put("deviceId", storagePosition.getStorage());
        param.put("target", POSITION_ORDER.get(businessTask.getPutStorageOnNum()));
        boolean success = false;
        RobotResponse robotResponse = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            robotResponse = robotRequestService.put(param, putXSN, RobotResponse.class);
            log.info("调度底盘送上舱到移动平台挂载接口返回数据：" + JSON.toJSONString(robotResponse));
            if (robotResponse.getCode() != 200) {
                log.warn("第" + retryTime + "次调用调度底盘送上舱到移动平台挂载接口失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用调度底盘送上舱到移动平台挂载接口失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用调度底盘送上舱到移动平台挂载接口失败，3秒后重试");
                try {
                    Thread.sleep(DateTimeUtil.SECOND * 3);
                } catch (InterruptedException e) {
                    log.error(e.getMessage());
                }
            } else {
                success = true;
            }
        }
        if (robotResponse.getCode() != 200 && robotResponse.getCode() != 1011) {
            log.error("调度底盘从送上舱到移动平台挂载接口失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】调度底盘从送上舱到移动平台挂载接口失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "调度底盘送上舱到移动平台挂载接口失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "AGV故障");
        } else {
            log.info("调度底盘从送上舱到移动平台挂载接口成功，等待挂载完成");
            updateTaskinfoCacheDb(businessTask, "调度底盘送上舱【" + storagePosition.getStorage() + "】到移动平台挂载点【" + POSITION_ORDER.get(businessTask.getPutStorageOnNum()) + "】接口成功，等待挂载完成");
        }
    }

    /**
     * 4.调度底盘从送上舱到移动平台挂载完成，创建配送任务，调度底盘归位
     */
    private void step_4(BusinessTask businessTask) {
        // 底盘归位自动执行，无需操作
        businessTask.setTaskStep(BusinessTaskStep.STEP_5);
        updateTaskInfo(businessTask);
        processTask();
    }

    /**
     * 5.底盘配送任务开始，控制升降机上升
     */
    @SneakyThrows
    private void step_5(BusinessTask businessTask) {
        Map<String, String> param = new HashMap<>();
        param.put("capacityResourceId", businessTask.getUtsTask().getCapacityresourceid());

        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(param, elevatorRise, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机上升接口返回数据：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台升降机上升接口失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用移动平台升降机上升接口失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用移动平台升降机上升接口失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }

        if (response == null || !response.getStatus()) {
            log.error("移动平台升降机上升失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】移动平台升降机上升失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "移动平台升降机上升失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "移动平台故障");
            return;
        }
        // 查询移动平台升降机状态
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < DateTimeUtil.MINUTE) {
            try {
                response = deviceRequestService.post(param, elevatorState, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机查询接口返回数据：" + JSON.toJSONString(response));
            if (response.getStatus()) {
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(response.getData()));
                JSONArray elevatorStateList = jsonObject.getJSONArray("elevatorStateList");
                for (int i = 0; i < elevatorStateList.size(); i++) {
                    JSONObject object = elevatorStateList.getJSONObject(i);
                    String state = object.getString("elevatorState");
                    if ("ON_TOP".equals(state)) {
                        businessTask.setTaskStep(BusinessTaskStep.STEP_6);
                        updateTaskInfo(businessTask);
                        processTask();
                        return;
                    }
                }
            }
            Thread.sleep(DateTimeUtil.SECOND * 2);
        }
    }

    /**
     * 6.升降机上升完成，移动平台前往门外
     */
    @SneakyThrows
    private void step_6(BusinessTask businessTask) {
        UtsTask task = businessTask.getUtsTask();
        Map<String, String> taskParam = new HashMap<>();
        taskParam.put("capacityResourceId", task.getCapacityresourceid());
        taskParam.put("drivingMissionName", businessTask.getTaskStep().getDesc());
        taskParam.put("targetParkPointId", outdoor);
        taskParam.put("arrivedRange", "-1");

        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(taskParam, createAndRunWithTargetParkPoint, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("创建移动平台任务返回的信息：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }
        if (response == null || !response.getStatus()) {
            log.error("移动平台前往大门外失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】移动平台前往大门外失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "移动平台前往大门外失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "移动平台故障");
            return;
        }
        updateMptaskinfoToCacheTask(businessTask, response, task);
    }

    /**
     * 7.移动平台到达门外，控制升降机下降
     */
    @SneakyThrows
    private void step_7(BusinessTask businessTask) {
        Map<String, String> param = new HashMap<>();
        param.put("capacityResourceId", businessTask.getUtsTask().getCapacityresourceid());

        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(param, elevatorDecline, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机下降接口返回数据：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台升降机下降接口失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用移动平台升降机下降接口失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用移动平台升降机下降接口失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }
        if (response == null || !response.getStatus()) {
            log.error("移动平台升降机下降失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】移动平台升降机下降失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "移动平台升降机下降失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "移动平台故障");
            return;
        }
        // 查询移动平台升降机状态
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < DateTimeUtil.MINUTE) {
            try {
                response = deviceRequestService.post(param, elevatorState, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机查询接口返回数据：" + JSON.toJSONString(response));
            if (response.getStatus()) {
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(response.getData()));
                JSONArray elevatorStateList = jsonObject.getJSONArray("elevatorStateList");
                for (int i = 0; i < elevatorStateList.size(); i++) {
                    JSONObject object = elevatorStateList.getJSONObject(i);
                    String state = object.getString("elevatorState");
                    if ("ON_BOTTOM".equals(state)) {
                        businessTask.setTaskStep(BusinessTaskStep.STEP_7_1);
                        updateTaskInfo(businessTask);
                        processTask();
                        return;
                    }
                }
            }
            Thread.sleep(DateTimeUtil.SECOND * 2);
        }
    }

    /**
     * 7.1 升降机下降完成，等待投递
     *
     * @param businessTask
     */
    private void step_7_1(BusinessTask businessTask) {
        businessTask.setLastDeliverTime(System.currentTimeMillis());
        updateTaskInfo(businessTask);
        updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_WAITING, null);
    }

    /**
     * 7.2 货物投递完成，控制升降机上升
     *
     * @param businessTask
     */
    @SneakyThrows
    private void step_7_2(BusinessTask businessTask) {
        Map<String, String> param = new HashMap<>();
        param.put("capacityResourceId", businessTask.getUtsTask().getCapacityresourceid());

        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(param, elevatorRise, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机上升接口返回数据：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台升降机上升接口失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用移动平台升降机上升接口失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用移动平台升降机上升接口失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }

        if (response == null || !response.getStatus()) {
            log.error("移动平台升降机上升失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】移动平台升降机上升失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "移动平台升降机上升失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "移动平台故障");
            return;
        }
        // 查询移动平台升降机状态
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < DateTimeUtil.MINUTE) {
            try {
                response = deviceRequestService.post(param, elevatorState, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机查询接口返回数据：" + JSON.toJSONString(response));
            if (response.getStatus()) {
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(response.getData()));
                JSONArray elevatorStateList = jsonObject.getJSONArray("elevatorStateList");
                for (int i = 0; i < elevatorStateList.size(); i++) {
                    JSONObject object = elevatorStateList.getJSONObject(i);
                    String state = object.getString("elevatorState");
                    if ("ON_TOP".equals(state)) {
                        businessTask.setTaskStep(BusinessTaskStep.STEP_8);
                        updateTaskInfo(businessTask);
                        processTask();
                        return;
                    }
                }
            }
            Thread.sleep(DateTimeUtil.SECOND * 2);
        }
    }


    /**
     * 8.收到投递完成回调，移动平台前往接驳点
     */
    @SneakyThrows
    private void step_8(BusinessTask businessTask) {
        updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_RUNNING, null);
        UtsTask task = businessTask.getUtsTask();
        Map<String, String> taskParam = new HashMap<>();
        taskParam.put("capacityResourceId", task.getCapacityresourceid());
        taskParam.put("drivingMissionName", businessTask.getTaskStep().getDesc());
        taskParam.put("targetParkPointId", transferPoint);
        taskParam.put("arrivedRange", "-1");

        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(taskParam, createAndRunWithTargetParkPoint, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("创建移动平台任务返回的信息：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }
        if (response == null || !response.getStatus()) {
            log.error("移动平台前往接驳点失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】移动平台前往接驳点失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "移动平台前往接驳点失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "移动平台故障");
            return;
        }
        updateMptaskinfoToCacheTask(businessTask, response, task);
    }

    /**
     * 9.移动平台到达接驳点，控制升降机下降
     */
    @SneakyThrows
    private void step_9(BusinessTask businessTask) {
        Map<String, String> param = new HashMap<>();
        param.put("capacityResourceId", businessTask.getUtsTask().getCapacityresourceid());

        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(param, elevatorDecline, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机下降接口返回数据：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台升降机下降接口失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用移动平台升降机下降接口失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用移动平台升降机下降接口失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }

        if (response == null || !response.getStatus()) {
            log.error("移动平台升降机下降失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】移动平台升降机下降失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "移动平台升降机下降失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "移动平台故障");
            return;
        }
        // 查询移动平台升降机状态
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < DateTimeUtil.MINUTE) {
            try {
                response = deviceRequestService.post(param, elevatorState, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机查询接口返回数据：" + JSON.toJSONString(response));
            if (response.getStatus()) {
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(response.getData()));
                JSONArray elevatorStateList = jsonObject.getJSONArray("elevatorStateList");
                for (int i = 0; i < elevatorStateList.size(); i++) {
                    JSONObject object = elevatorStateList.getJSONObject(i);
                    String state = object.getString("elevatorState");
                    if ("ON_BOTTOM".equals(state)) {
                        businessTask.setTaskStep(BusinessTaskStep.STEP_10);
                        updateTaskInfo(businessTask);
                        processTask();
                        return;
                    }
                }
            }
            Thread.sleep(DateTimeUtil.SECOND * 2);
        }
    }

    /**
     * 保存任务明细到缓存和数据库
     *
     * @param businessTask
     * @param
     */
    public void updateTaskinfoCacheDb(BusinessTask businessTask, String detailStr) {
        businessTask.getDetail().add(DateTimeUtil.dateTime_s_now() + " " + detailStr);
        businessTask.getUtsTask().setDetail(JSON.toJSONString(businessTask.getDetail()));
        updateTaskInfo(businessTask);
        utsTaskService.saveOrUpdate(businessTask.getUtsTask());
    }

    /**
     * 10.升降机下降到位，调度底盘从移动平台接取上舱
     */
    private void step_10(BusinessTask businessTask) {
        StoragePosition storagePosition = businessTask.getStorages().get(businessTask.getTakeStorageDownNum());
        Map<String, String> param = new HashMap<>();
        param.put("storeId", storeId);
        param.put("deviceId", storagePosition.getStorage());
        param.put("target", POSITION_ORDER.get(businessTask.getTakeStorageDownNum()));

        boolean success = false;
        RobotResponse robotResponse = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            robotResponse = robotRequestService.put(param, takeXSTH, RobotResponse.class);
            log.info("调度底盘从移动平台接取上舱接口返回数据：" + JSON.toJSONString(robotResponse));
            if (robotResponse.getCode() != 200) {
                log.warn("第" + retryTime + "次调度底盘从移动平台接取上舱接口失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调度底盘从移动平台接取上舱接口失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调度底盘从移动平台接取上舱接口失败，3秒后重试");
                try {
                    Thread.sleep(DateTimeUtil.SECOND * 3);
                } catch (InterruptedException e) {
                    log.error(e.getMessage());
                }
            } else {
                success = true;
            }
        }

        if (robotResponse.getCode() != 200 && robotResponse.getCode() != 1011) {
            log.error("调度底盘从移动平台接取上舱接口失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】调度底盘从移动平台接取上舱接口失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "调度底盘从移动平台接取上舱接口失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "AGV故障");
        } else {
            log.info("调度底盘从移动平台接取上舱接口成功，等待挂载完成");
            updateTaskinfoCacheDb(businessTask, "调度底盘从移动平台挂载点【" + POSITION_ORDER.get(businessTask.getTakeStorageDownNum()) + "】接取上舱【" + storagePosition.getStorage() + "】接口成功，等待接取完成");
        }
    }

    /**
     * 11.调度底盘从移动平台接取上舱完成，控制升降机上升
     */
    @SneakyThrows
    private void step_11(BusinessTask businessTask) {
        Map<String, String> param = new HashMap<>();
        param.put("capacityResourceId", businessTask.getUtsTask().getCapacityresourceid());

        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(param, elevatorRise, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机上升接口返回数据：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台升降机上升接口失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用移动平台升降机上升接口失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用移动平台升降机上升接口失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }
        if (response == null || !response.getStatus()) {
            log.error("移动平台升降机上升失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】移动平台升降机上升失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "移动平台升降机上升失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "移动平台故障");
            return;
        }
        // 查询移动平台升降机状态
        long startTime = System.currentTimeMillis();
        while (System.currentTimeMillis() - startTime < DateTimeUtil.MINUTE) {
            try {
                response = deviceRequestService.post(param, elevatorState, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("调用移动平台升降机查询接口返回数据：" + JSON.toJSONString(response));
            if (response.getStatus()) {
                JSONObject jsonObject = JSON.parseObject(JSON.toJSONString(response.getData()));
                JSONArray elevatorStateList = jsonObject.getJSONArray("elevatorStateList");
                for (int i = 0; i < elevatorStateList.size(); i++) {
                    JSONObject object = elevatorStateList.getJSONObject(i);
                    String state = object.getString("elevatorState");
                    if ("ON_TOP".equals(state)) {
                        businessTask.setTaskStep(BusinessTaskStep.STEP_13);
                        updateTaskInfo(businessTask);
                        processTask();
                        return;
                    }
                }
            }
            Thread.sleep(DateTimeUtil.SECOND * 2);
        }
    }

    /**
     * 12.升降机上升到位，移动平台前往充电桩
     */
    @SneakyThrows
    private void step_12(BusinessTask businessTask) {
        UtsTask task = businessTask.getUtsTask();
        Map<String, String> taskParam = new HashMap<>();
        taskParam.put("capacityResourceId", task.getCapacityresourceid());
        taskParam.put("drivingMissionName", businessTask.getTaskStep().getDesc());
        taskParam.put("targetParkPointId", chargingPile);
        taskParam.put("arrivedRange", "-1");

        boolean success = false;
        DevResponse response = null;
        int retryTime = 0;
        while (!success && retryTime <= 3) {
            retryTime++;
            try {
                response = deviceRequestService.post(taskParam, createAndRunWithTargetParkPoint, DevResponse.class);
            } catch (Exception e) {
                Thread.sleep(DateTimeUtil.SECOND * 3);
                continue;
            }

            log.info("创建移动平台任务返回的信息：" + JSON.toJSONString(response));
            if (!response.getStatus()) {
                log.warn("第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                updateTaskinfoCacheDb(businessTask, "第" + retryTime + "次调用移动平台创建任务失败，3秒后重试");
                Thread.sleep(DateTimeUtil.SECOND * 3);
            } else {
                success = true;
            }
        }

        if (response == null || !response.getStatus()) {
            log.error("移动平台前往充电桩失败，任务失败！");
            utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】移动平台前往充电桩失败，任务失败！");
            businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_FAIL);
            businessTask.getUtsTask().setFinishtime(new Date());
            updateTaskinfoCacheDb(businessTask, "移动平台前往充电桩失败，任务失败！");
            updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_EXCEPTION, "移动平台故障");
            return;
        }
        updateMptaskinfoToCacheTask(businessTask, response, task);
    }

    private void step_13(BusinessTask businessTask) {
        log.info("任务执行完成");
        utsWsServer.sendAllMessage(DateTimeUtil.dateTime_s_now() + "-" + "【移动平台】任务执行完成");
        businessTask.getUtsTask().setStatus(UtsConstants.MP_TASK_SUCCESS);
        businessTask.getUtsTask().setFinishtime(new Date());
        businessTask.getDetail().add(DateTimeUtil.dateTime_s_now() + " " + "任务执行完成");
        businessTask.getUtsTask().setDetail(JSON.toJSONString(businessTask.getDetail()));
        utsTaskService.saveOrUpdate(businessTask.getUtsTask());
        updateOrderStatus(businessTask.getMpOrderId(), MP_ORDER_DONE, null);
        clearTaskInfo(businessTask.getUtsTask().getCapacityresourceid());
    }

    private void updateOrderStatus(String orderId, Integer orderStatus, String exceptionDetail) {
        UtsMpOrder byId = utsMpOrderService.getById(orderId);
        if (byId != null) {
            if (StringUtils.hasText(exceptionDetail)) {
                byId.setExceptionDetail(exceptionDetail);
            }
            byId.setOrderStatus(orderStatus);
            utsMpOrderService.saveOrUpdate(byId);
        }
    }

}
