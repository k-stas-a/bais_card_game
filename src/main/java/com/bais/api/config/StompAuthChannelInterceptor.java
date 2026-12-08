package com.bais.api.config;

import com.bais.api.model.GameSession;
import com.bais.api.service.GameService;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.messaging.support.MessageHeaderAccessor;
import org.springframework.stereotype.Component;

@Component
public class StompAuthChannelInterceptor implements ChannelInterceptor {

    private final GameService gameService;

    public StompAuthChannelInterceptor(GameService gameService) {
        this.gameService = gameService;
    }

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = MessageHeaderAccessor.getAccessor(message, StompHeaderAccessor.class);
        if (accessor == null) return message;

        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            String token = accessor.getFirstNativeHeader("X-Player-Token");
            System.out.println("🔌 CONNECT с токеном: " + token);

            if (token != null && !token.isBlank()) {
                GameSession session = gameService.findGameByToken(token);
                if (session != null) {
                    String playerName = session.getPlayerNameByToken(token);
                    if (playerName != null) {
                        accessor.setUser(new StompPrincipal(playerName));
                        System.out.println("✅ Principal установлен: " + playerName);
                    } else {
                        System.out.println("⚠️ Игрок по токену не найден");
                    }
                } else {
                    System.out.println("⚠️ Игра по токену не найдена (сервер перезапущен?)");
                }
            } else {
                System.out.println("⚠️ Токен не передан");
            }
        }
        return message;
    }
}