package com.crsc.uts.service.robot;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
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
public class RobotUpdateService {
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
    @Qualifier("utsRobotDeliveryTasksServiceImpl")
    @Autowired
    private IUtsRobotDeliveryTasksService utsRobotDeliveryTasksService;
    private boolean inited = false;


    /**
     * 同步机器人状态-任务表
     */
    public void utsRobotDeliveryTasksUpdate() {
        // 更新utsRobotDeliveryTasks的状态，只获取状态为0:已创建, 1:进行中,5:等待投递的数据
        List<UtsRobotDeliveryTasks> deliveryTasksList = utsRobotDeliveryTasksService.list(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UtsRobotDeliveryTasks>()
                        .in("simple_state", "0", "1", "5")
        );
        syncRobotStatus(deliveryTasksList, "同步机器人状态-任务表_");
    }

    /**
     * 同步机器人状态-订单表
     */
    public void utsRobotOrderUpdate() {
        // 更新utsRobotOrder的状态，只获取状态为0:已创建, 1:进行中,5:等待投递的数据
        List<UtsRobotOrder> robotOrderList = utsRobotOrderService.list(
                new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UtsRobotOrder>()
                        .in("simple_state", "0", "1", "5")
        );
        syncRobotStatus(robotOrderList, "同步机器人状态-订单表_");
    }


    /**
     *
     * @param taskInfo 任务信息
     */
    private void updateRobotOrderAndTaskStatus(JSONObject taskInfo) {
        try {
            String outTaskId = taskInfo.getString("outTaskId");
            String status = taskInfo.getString("status");

            // 调用 RobotUpdateService 中的方法更新状态
            updateTaskAndOrderStatus(status, outTaskId);
        } catch (Exception e) {
            log.info("更新机器人订单和任务状态至数据库时发生错误: " + e.getMessage());
        }
    }

    /**
     * 更新任务状态和详情
     *
     * @param status      任务状态
     * @param outTaskId   任务ID
     */
    public void updateTaskAndOrderStatus(String status, String outTaskId) {
        // 检查状态是否在状态翻译映射中，不在则不更新
        if (!STATUS_TRANSLATION.containsKey(status)) {
            return;
        }
        
        // 生成状态详情
        String statusDesc = STATUS_TRANSLATION.getOrDefault(status, status);
        String currentTime = DateTimeUtil.dateTime_s_now();
        String detailEntry = currentTime + " " + statusDesc;

        // 获取状态分类
        String statusCategory = STATUS_CATEGORY_MAP.getOrDefault(status, "0"); // 默认创建状态

        // 更新utsRobotDeliveryTasks
        UtsRobotDeliveryTasks deliveryTask = utsRobotDeliveryTasksService.getOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UtsRobotDeliveryTasks>().eq("out_task_id", outTaskId));
        if (deliveryTask != null) {
            boolean statusChanged = !status.equals(deliveryTask.getStatus());
            boolean simpleStateChanged = !statusCategory.equals(deliveryTask.getSimpleState());
            
            if (statusChanged || simpleStateChanged) {
                deliveryTask.setStatus(status);
                deliveryTask.setSimpleState(statusCategory);

                if ("4".equals(statusCategory)||"6".equals(statusCategory)||"7".equals(statusCategory)) {
                    deliveryTask.setCausation(statusDesc);
                } else {
                    deliveryTask.setCausation("");
                }

                updateDetailField(deliveryTask, detailEntry);
                deliveryTask.setUpdateTime(new Date());
                utsRobotDeliveryTasksService.saveOrUpdate(deliveryTask);
                log.info("更新任务状态和详情：outTaskId={}, status={}, category={}", outTaskId, status, statusCategory);
            }
        }

        // 更新utsRobotOrder
        UtsRobotOrder robotOrder = utsRobotOrderService.getOne(new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<UtsRobotOrder>().eq("out_task_id", outTaskId));
        if (robotOrder != null) {
            boolean statusChanged = !status.equals(robotOrder.getStatus());
            boolean simpleStateChanged = !statusCategory.equals(robotOrder.getSimpleState());
            
            if (statusChanged || simpleStateChanged) {
                robotOrder.setStatus(status);
                robotOrder.setSimpleState(statusCategory);

                if ("4".equals(statusCategory)||"6".equals(statusCategory)||"7".equals(statusCategory)) {
                    robotOrder.setCausation(statusDesc);
                } else {
                    robotOrder.setCausation(null);
                }

                updateDetailField(robotOrder, detailEntry);
                robotOrder.setUpdateTime(new Date());
                utsRobotOrderService.saveOrUpdate(robotOrder);
                log.info("更新订单状态和详情：outTaskId={}, status={}, category={}", outTaskId, status, statusCategory);
            }
        }
    }

    /**
     * 检查是否超时
     *
     * @param createTime 创建时间
     * @return 是否超时
     */
    public boolean isTimeout(Date createTime) {
        if (createTime == null) {
            return false;
        }
        Date now = new Date();
        long diff = now.getTime() - createTime.getTime();
        long diffHours = diff / (60 * 60 * 1000);
        return diffHours >= 2;
    }

    /**
     * 同步机器人状态的通用方法
     * @param taskList 任务列表
     * @param logPrefix 日志前缀
     */
    private void syncRobotStatus(List<? extends Object> taskList, String logPrefix) {
        for (Object task : taskList) {
            String outTaskId = null;
            try {
                // 通过反射获取outTaskId字段值
                java.lang.reflect.Field outTaskIdField = task.getClass().getDeclaredField("outTaskId");
                outTaskIdField.setAccessible(true);
                outTaskId = (String) outTaskIdField.get(task);
            } catch (Exception e) {
                log.error(logPrefix + "获取outTaskId失败", e);
                continue;
            }
            
            if (outTaskId == null) {
                continue;
            }
            
            Map<String, Object> requestParams = new HashMap<>();
            requestParams.put("outTaskId", outTaskId);
            requestParams.put("storeId", storeId);
            RobotResponse robotResponse = robotRequestService.get(taskStatus, requestParams, RobotResponse.class);
            if (robotResponse.getCode() != 200) {
                log.error(logPrefix + "获取机器人平台设备列表信息失败");
                continue;
            }
            log.debug(logPrefix + "详细信息：" + JSON.toJSONString(robotResponse));

            // 解析响应数据，更新任务状态
            if (robotResponse.getData() != null) {
                Map<String, Object> taskData = BeanUtil.objectTobean(robotResponse.getData(), Map.class);
                String status = (String) taskData.get("status");
                String responseOutTaskId = (String) taskData.get("outTaskId");

                if (status != null && responseOutTaskId != null) {
                    // 使用新的辅助方法更新任务和订单状态
                    updateTaskAndOrderStatus(status, responseOutTaskId);
                }
            }
        }
    }


    /**
     * 更新detail字段，累加状态信息
     *
     * @param entity      包含detail字段的实体
     * @param detailEntry 新的状态信息条目
     */
    private void updateDetailField(Object entity, String detailEntry) {
        try {
            // 使用反射获取detail字段
            java.lang.reflect.Field detailField = entity.getClass().getDeclaredField("detail");
            detailField.setAccessible(true);
            String currentDetail = (String) detailField.get(entity);

            // 解析现有detail为列表
            List<String> detailList = new ArrayList<>();
            if (currentDetail != null && !currentDetail.isEmpty()) {
                try {
                    // 使用JSON解析器解析detail字段
                    JSONArray jsonArray = JSON.parseArray(currentDetail);
                    for (Object obj : jsonArray) {
                        if (obj != null) {
                            String entry = obj.toString();
                            if (!entry.isEmpty()) {
                                detailList.add(entry);
                            }
                        }
                    }
                } catch (Exception e) {
                    // JSON解析失败，尝试手动解析（兼容旧格式）
                    currentDetail = currentDetail.trim();
                    if (currentDetail.startsWith("[")) {
                        currentDetail = currentDetail.substring(1);
                    }
                    if (currentDetail.endsWith("]")) {
                        currentDetail = currentDetail.substring(0, currentDetail.length() - 1);
                    }
                    // 分割字符串，处理引号
                    String[] entries = currentDetail.split(",");
                    for (String entry : entries) {
                        entry = entry.trim();
                        if (entry.startsWith("\"")) {
                            entry = entry.substring(1);
                        }
                        if (entry.endsWith("\"")) {
                            entry = entry.substring(0, entry.length() - 1);
                        }
                        if (!entry.isEmpty()) {
                            detailList.add(entry);
                        }
                    }
                }
            }

            // 检查是否与上一条数据内容一致（基于时间戳后的内容）
            boolean contentSameAsLast = false;
            String entryContent = detailEntry.substring(detailEntry.indexOf(" ") + 1);
            if (!detailList.isEmpty()) {
                String lastEntry = detailList.get(detailList.size() - 1);
                String lastEntryContent = lastEntry.substring(lastEntry.indexOf(" ") + 1);
                if (lastEntryContent.equals(entryContent)) {
                    contentSameAsLast = true;
                }
            }

            // 如果与上一条内容不同，添加新条目
            if (!contentSameAsLast) {
                detailList.add(detailEntry);
                // 重新构建detail字符串
                StringBuilder newDetail = new StringBuilder("[");
                for (int i = 0; i < detailList.size(); i++) {
                    newDetail.append("\"").append(detailList.get(i)).append("\"");
                    if (i < detailList.size() - 1) {
                        newDetail.append(",");
                    }
                }
                newDetail.append("]");
                // 设置新的detail值
                detailField.set(entity, newDetail.toString());
            }
        } catch (Exception e) {
            log.error("更新detail字段失败", e);
        }
    }

}
