# Thermometer WebSocket Service(thermometerIoTBack)

This project exposes a WebSocket endpoint that streams real-time temperature and humidity data to connected clients.
The service is part of an IoT pipeline, where sensor data (from an ESP8266) is received through MQTT and then pushed live to WebSocket consumers such as browsers, dashboards, and mobile apps.

## 🌐 WebSocket Endpoint

Clients connect using:

```
ws://localhost:8080/thermometer
```

Once connected, they automatically receive JSON messages like:

```
{
"temperature": 25.30,
"humidity": 60.20
}

```

There is no need to send messages to the server — the connection is read-only.

## ⚙️ How It Works
1. The backend subscribes to MQTT topics
2. Each new message updates internal values
3. The service broadcasts the updated DTO to all connected WebSocket sessions

Key components:

WebSocketConfig

Registers the WebSocket endpoint:

```
registry.addHandler(handler, "/thermometer")
.setAllowedOrigins("*");
```

Stores active sessions and broadcasts messages:

```
public void broadcast(String json) {
for (WebSocketSession session : sessions) {
    session.sendMessage(new TextMessage(json));
    }
}
```

## 🧪 Testing with Postman (or any WebSocket client)

1. Open Postman
2. Choose WebSocket
3. Connect to:

```
ws://localhost:8080/thermometer
```

If data is arriving from MQTT, messages will appear automatically.

## 🚀 Requirements
- Java 17

 - Maven

 - Spring Boot 2.7.x

## ▶️ Typical Use Cases

✔ Real-time dashboards

✔ IoT monitoring panels

✔ Browser-based visualizations

✔ Mobile apps needing live sensor data

