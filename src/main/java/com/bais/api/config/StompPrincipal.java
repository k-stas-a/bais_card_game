package com.bais.api.config;

import java.security.Principal;

/**
 * Простой Principal для WebSocket-сессии.
 * Имя = имя игрока. Spring использует его для маршрутизации /user/queue/...
 */
public record StompPrincipal(String name) implements Principal {
    @Override
    public String getName() {
        return name;
    }
}
