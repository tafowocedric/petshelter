package com.petshelter.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.context.WebServerInitializedEvent;
import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Component
public class WebServerLog {
    private static final Logger log = LoggerFactory.getLogger(WebServerLog.class);

    @EventListener
    public void onStarted(WebServerInitializedEvent event) {
        log.info("[Веб] Сервер запущен на http://localhost:{}", event.getWebServer().getPort());
    }

    @EventListener
    public void onStopped(ContextClosedEvent event) {
        log.info("[Веб] Сервер остановлен.");
    }
}
