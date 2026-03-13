package com.crsc.uts.controller;

/**
 * @author chenliangming
 * @description
 */

import jakarta.websocket.*;
import jakarta.websocket.server.ServerEndpoint;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.CopyOnWriteArraySet;

@Component
@Slf4j
@ServerEndpoint("/agv/gis")
public class UtsGisWsServer {

    private Session session;

    private static CopyOnWriteArraySet<UtsGisWsServer> webSockets = new CopyOnWriteArraySet<>();

    @OnOpen
    public void onOpen(Session session) {
        try {
            this.session = session;
            webSockets.add(this);
            log.info("【uts Coordinate websocket消息】有新的连接，总数为:" + webSockets.size());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @OnClose
    public void onClose() {
        try {
            webSockets.remove(this);
            log.info("【uts Coordinate websocket消息】连接断开，总数为:" + webSockets.size());
        } catch (Exception e) {
            log.error(e.getMessage(), e);
        }
    }

    @OnMessage
    public void onMessage(String message) {
        log.debug("【uts websocket消息】收到客户端消息:" + message);
    }

    @OnError
    public void onError(Session session, Throwable error) {
        // 处理EOFException等WebSocket错误
        if (error instanceof java.io.EOFException) {
            log.debug("【uts websocket消息】客户端连接已关闭");
        } else {
            log.error("【uts websocket消息】发生错误:", error);
        }
    }

    // 此为广播消息
    public void sendAllMessage(String message) {
        log.debug("【uts Coordinate websocket消息】广播消息:" + message);
        for (UtsGisWsServer webSocket : webSockets) {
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
