# Customer Support Microservice

Microserviciu de suport pentru clienți care oferă funcționalități de chat automatizat, integrat în sistemul Energy System. Serviciul utilizează o abordare hibridă: răspunsuri bazate pe reguli pentru întrebări frecvente și serviciu AI (Google Gemini) pentru întrebări complexe.


##  Tehnologii

- **Java 17**
- **Spring Boot 3.3.3**
- **Spring Data JPA**
- **PostgreSQL**
- **RabbitMQ** (Spring AMQP)
- **Google Gemini AI** (google-genai 1.0.0)
- **WebSocket** (Spring WebSocket)
- **Lombok**
- **Maven**

## Arhitectură

Serviciul folosește o arhitectură microserviciu cu următoarele componente principale:

1. **CustomerSupportController**: Expune API REST pentru chat
2. **RuleBasedService**: Gestionează răspunsurile bazate pe reguli predefinite
3. **AIDrivenService**: Integrează Google Gemini AI pentru răspunsuri inteligente
4. **WebSocketForwarder**: Trimite mesaje prin RabbitMQ către alte servicii
5. **RabbitMQConfig**: Configurează cozile și exchange-urile RabbitMQ


##  Configurare
```properties
# RabbitMQ Configuration
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USER=admin
RABBITMQ_PASS=admin

# Gemini AI Configuration
gemini.api.key=your_gemini_api_key
```
### Configurare RabbitMQ
- Exchange: `sync.exchange`
- Routing Keys:
  - `chat.message`
  - `chat.client.to.admin`
  - `chat.admin.to.client`



## Structură Proiect

```
CustomerSupportMicroservice/
├── chat-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   │   └── com/example/chatservice/
│   │   │   │       ├── config/
│   │   │   │       │   └── RabbitMQConfig.java
│   │   │   │       ├── controller/
│   │   │   │       │   └── CustomerSupportController.java
│   │   │   │       ├── entities/
│   │   │   │       │   └── ChatMessage.java
│   │   │   │       ├── services/
│   │   │   │       │   ├── AIDrivenService.java
│   │   │   │       │   ├── RuleBasedService.java
│   │   │   │       │   └── WebSocketForwarder.java
│   │   │   │       └── CustomerSupportApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   ├── Dockerfile
│   ├── pom.xml
│   └── postman_collection.json
└── README.md
```
