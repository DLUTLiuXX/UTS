package com.crsc.uts.controller;

/**
 * @author chenliangming
 * @description
 */

import com.crsc.uts.service.PortalDataService;
import jakarta.websocket.OnClose;
import jakarta.websocket.OnMessage;
import jakarta.websocket.OnOpen;
import jakarta.websocket.Session;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.concurrent.CopyOnWriteArraySet;

@Component
@Slf4j
@ServerEndpoint("/portal/stats")
public class UtsPortalWsServer {

    private Session session;

    private static CopyOnWriteArraySet<UtsPortalWsServer> webSockets = new CopyOnWriteArraySet<>();


    //避免初次调用出现空指针的情况
    private static PortalDataService portalDataService;
    @Autowired
    private void setPortalDataService(PortalDataService portalDataService){
        UtsPortalWsServer.portalDataService = portalDataService;
    }

    @OnOpen
    public void onOpen(Session session) {
        try {
            this.session = session;
            webSockets.add(this);
            log.info("【uts Portal websocket消息】有新的连接，总数为:" + webSockets.size());
            if (portalDataService != null) {
                this.session.getAsyncRemote().sendText(portalDataService.portalMsgGet());
                log.info("【uts Portal websocket消息】已发送初始统计数据");
            } else {
                log.warn("【uts Portal websocket消息】portalDataService未初始化，无法发送初始统计数据");
            }
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @OnClose
    public void onClose() {
        try {
            webSockets.remove(this);
            log.info("【uts Portal websocket消息】连接断开，总数为:" + webSockets.size());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @OnMessage
    public void onMessage(String message) {
        log.info("【uts websocket消息】收到客户端消息:" + message);
    }

    // 此为广播消息
    public void sendAllMessage(String message) {
        //log.info("【uts Portal websocket消息】广播消息:" + message);
        for (UtsPortalWsServer webSocket : webSockets) {
            try {
                if (webSocket.session.isOpen()) {
                    webSocket.session.getAsyncRemote().sendText(message);
                }
            } catch (Exception e) {
                log.error(e.getMessage(), e);
            }
        }
    }

}
