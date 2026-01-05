package br.com.thermometer.service.impl;

import br.com.thermometer.config.ThermoWebSocketHandler;
import br.com.thermometer.dto.ThermometerDto;
import br.com.thermometer.service.IThermometerService;
import org.eclipse.paho.client.mqttv3.MqttClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.concurrent.atomic.AtomicReference;

@Service
public class ThermometerServiceImpl implements IThermometerService {

    @Autowired
    ThermoWebSocketHandler handler;

    @Value("${url.broker}")
    String URL_BROKER;

    @Value("${client.broker}")
    String CLIENT_BROKER;

    @Value("${topic.temperature}")
    String TOPIC_TEMPERATURE;

    @Value("${topic.humidity}")
    String TOPIC_HUMIDITY;

    private final AtomicReference<Float> temperature = new AtomicReference<>(0f);
    private final AtomicReference<Float> humidity = new AtomicReference<>(0f);

    @PostConstruct
    private void connectAndSubscribe(){
        try{
            MqttClient client = new MqttClient(URL_BROKER, CLIENT_BROKER);

            client.connect();

            client.subscribe(TOPIC_TEMPERATURE, (topic, msg) -> {
                float t = Float.parseFloat(new String(msg.getPayload()));
                System.out.println(t);
                temperature.set(t);
                pushUpdate();
            });

            client.subscribe(TOPIC_HUMIDITY, (topic, msg) -> {
                float h = Float.parseFloat(new String(msg.getPayload()));
                System.out.println(h);
                humidity.set(h);
                pushUpdate();
            });


        } catch (Exception e){
            e.printStackTrace();
        }
    }

    private void pushUpdate() {
        ThermometerDto dto = new ThermometerDto();
        dto.setTemperature(temperature.get());
        dto.setHumidity(humidity.get());

        handler.broadcast(dto);
    }

}
