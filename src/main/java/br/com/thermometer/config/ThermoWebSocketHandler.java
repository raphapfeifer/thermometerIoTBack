package br.com.thermometer.config;


import br.com.thermometer.dto.ThermometerDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


@Component
public class ThermoWebSocketHandler extends TextWebSocketHandler {

    private static final Logger logger = LoggerFactory.getLogger(ThermoWebSocketHandler.class);

    @Autowired
    private ObjectMapper mapper;

    private final List<WebSocketSession> sessions = new CopyOnWriteArrayList<>();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        sessions.add(session);
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        sessions.remove(session);
    }

    public void broadcast(ThermometerDto dto) {
        try{
            String json = mapper.writeValueAsString(dto);

            for(WebSocketSession session : sessions){
                session.sendMessage(new TextMessage(json));
            }
        }catch (JsonProcessingException e){
            logger.error("Error when try to send message", e);
        }catch (IOException e){
            logger.error("Error when try to convert dto to json", e);
        }
    }
}
