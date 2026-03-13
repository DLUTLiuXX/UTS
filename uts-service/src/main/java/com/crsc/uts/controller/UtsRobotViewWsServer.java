package com.crsc.uts.controller;

/**
 * @author chenliangming
 * @description
 */

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.crsc.uts.bean.robot.RobotView;
import com.crsc.uts.common.BeanUtil;
import com.crsc.uts.entity.UtsRobotDeliveryTasks;
import com.crsc.uts.service.IUtsRobotDeliveryTasksService;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.context.support.SpringBeanAutowiringSupport;

import java.util.concurrent.CopyOnWriteArraySet;

@Component
@Slf4j
@ServerEndpoint("/robotview/data")
public class UtsRobotViewWsServer {

    private Session session;

    private static CopyOnWriteArraySet<UtsRobotViewWsServer> webSockets = new CopyOnWriteArraySet<>();
    @Qualifier("utsRobotDeliveryTasksServiceImpl")
    @Autowired
    private IUtsRobotDeliveryTasksService utsRobotDeliveryTasksService;
    @OnOpen
    public void onOpen(Session session) {
        try {
            this.session = session;
            webSockets.add(this);
            log.info("【uts robotview websocket消息】有新的连接，总数为:" + webSockets.size());

            // 获取Spring管理的服务Bean
            if (utsRobotDeliveryTasksService == null) {
                log.error("无法获取IUtsRobotDeliveryTasksService Bean");
                return;
            }
            // 查询任务表，选择当前simplestate为1的最新更新的数据
            QueryWrapper<UtsRobotDeliveryTasks> queryWrapper = new QueryWrapper<>();
            queryWrapper.eq("simple_state", "1")
                    .orderByDesc("update_time")
                    .last("LIMIT 1");
            UtsRobotDeliveryTasks latestTask = utsRobotDeliveryTasksService.getOne(queryWrapper);
            
            //机器人创建任务信息发送至前端
            RobotView robotView = new RobotView();
            if (latestTask != null) {
                robotView.setDeviceId(latestTask.getDeviceId());
                robotView.setOutTaskId(latestTask.getOutTaskId());
                robotView.setStatus(latestTask.getStatus());
                log.info("查询到最新任务数据：" + JSON.toJSONString(latestTask));
            } else {
                log.warn("未查询到最新任务数据，返回固定值");
                // 查询最新的任务数据
                QueryWrapper<UtsRobotDeliveryTasks> latestQueryWrapper = new QueryWrapper<>();
                latestQueryWrapper.orderByDesc("update_time").last("LIMIT 1");
                UtsRobotDeliveryTasks latestTaskOverall = utsRobotDeliveryTasksService.getOne(latestQueryWrapper);
                if (latestTaskOverall != null) {
                    robotView.setDeviceId(latestTaskOverall.getDeviceId());
                    robotView.setOutTaskId("");
                    robotView.setStatus("PENDING");
                    log.info("获取到最新任务的DeviceId：" + latestTaskOverall.getDeviceId());
                } else {
                    robotView.setOutTaskId("");
                    robotView.setStatus("PENDING");
                    log.warn("未查询到任何任务数据");
                }
            }
            this.sendAllMessage(JSON.toJSONString(BeanUtil.beanToMap(robotView)));
            log.info("发送给前端的小车设备信息，机器人状态：" + robotView.getStatus() + ";发送内容：" + JSON.toJSONString(BeanUtil.beanToMap(robotView)));

        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @OnClose
    public void onClose() {
        try {
            webSockets.remove(this);
            log.info("【robotview websocket消息】连接断开，总数为:" + webSockets.size());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @OnMessage
    public void onMessage(String message) {
        log.debug("【uts websocket消息】收到客户端消息:" + message);
    }

    // 此为广播消息
    public void sendAllMessage(String message) {
        log.debug("【uts robotview websocket消息】广播消息:" + message);
        for (UtsRobotViewWsServer webSocket : webSockets) {
            new Thread(() -> {
                try {
                    if (webSocket.session.isOpen()) {
                        webSocket.session.getAsyncRemote().sendText(message);
                    }
                } catch (Exception e) {
                    log.error(e.getMessage(), e);
                }
            }).start();
        }
    }

}
