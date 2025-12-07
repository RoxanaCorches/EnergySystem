# Device Data Simulator

## Descriere

Device Data Simulator este o aplicatie Spring Boot care simulează date de consum energetic pentru dispozitive și le trimite prin RabbitMQ. Serviciul generează măsurători realiste de consum energetic bazate pe pattern-uri temporale (ora zilei) și le publică într-o coadă RabbitMQ pentru procesare ulterioară.

## Structura Proiectului

```
devicesimulator-service/
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── example
│   │   │           └── devicesimulatorservice
│   │   │               ├── DeviceSimulatorApplication.java
│   │   │               ├── config
│   │   │               │   ├── EnergyPatternGenerator.java
│   │   │               │   └── RabbitMQConfig.java
│   │   │               ├── entities
│   │   │               │   └── Measurement.java
│   │   │               └── services
│   │   │                   └── DeviceDataSimulatorService.java
│   │   └── resources
│   │       └── application.properties
│   └── test
│       └── java
├── Dockerfile
├── mvnw
├── mvnw.cmd
├── pom.xml
└── postman_collection.json
```

- **`src/main/java/...`** — Codul sursă Spring Boot
- **`src/main/resources/application.properties`** — Configurarea aplicației
- **`postman_collection.json`** — Colecție Postman pentru testare (dacă există)
- **`pom.xml`** — Proiect Maven cu Spring Boot 3.3.3 și Java 17
- **`Dockerfile`** — Configurație Docker pentru containerizare

## Tehnologii Utilizate

- **Spring Boot 3.3.3** — Framework Java
- **Java 17** — Versiunea Java
- **RabbitMQ** — Message broker pentru comunicare asincronă
- **Spring AMQP** — Integrare RabbitMQ
- **Jackson** — Serializare JSON
- **Lombok** — Reducere boilerplate code
- **Maven** — Management dependențe
- **Docker** — Containerizare

## Cerințe

- **Java JDK 17** sau superior
- **RabbitMQ** server accesibil (configurabil în `application.properties`)
- **Maven** (inclus în proiect prin Maven Wrapper)

## Configurare

Toate setările importante sunt în `src/main/resources/application.properties` și pot fi suprascrise prin variabile de mediu:

| Scop              | Proprietate                | Variabilă Mediu | Implicit                               |
| ----------------- | -------------------------- | --------------- | -------------------------------------- |
| HTTP port         | `server.port`              | `PORT`          | `8085`                                 |
| RabbitMQ host     | `spring.rabbitmq.host`     | `RABBITMQ_HOST` | `rabbitmq`                             |
| RabbitMQ port     | `spring.rabbitmq.port`     | `RABBITMQ_PORT` | `5672`                                 |
| RabbitMQ username | `spring.rabbitmq.username` | `RABBITMQ_USER` | `admin`                                |
| RabbitMQ password | `spring.rabbitmq.password` | `RABBITMQ_PASS` | `admin`                                |
| Queue name        | `app.rabbitmq.queue`       | -               | `device.measurements`                  |
| Device ID         | `device.id`                | -               | `7fa62d68-257e-4c89-9d94-13afcb786068` |

### Cozi Utilizate

- **`device.measurements`** — Coadă pentru trimiterea măsurătorilor simulate

## Cum se Rulează

### Rulare Locală (Maven)

Din directorul `devicesimulator-service/`, rulează cu Maven Wrapper:

#### Windows (PowerShell)

```powershell
# 1) Setează variabilele de mediu dacă ai nevoie de valori non-implicite
$env:RABBITMQ_HOST="localhost"
$env:RABBITMQ_PORT="5672"
$env:RABBITMQ_USER="admin"
$env:RABBITMQ_PASS="admin"
$env:PORT="8085"

# 2) Pornește aplicația
.\mvnw.cmd spring-boot:run
```

### Rulare cu Docker
#### Rularea containerului

```bash
docker run -d \
  --name devicesimulator \
  -e RABBITMQ_HOST=rabbitmq \
  -e RABBITMQ_PORT=5672 \
  -e RABBITMQ_USER=admin \
  -e RABBITMQ_PASS=admin \
  devicesimulator-service:1.0.0
```
## Note Importante

- Serviciul rulează continuu și generează măsurători la fiecare 10 secunde
- Timezone-ul folosit este **Europe/Bucharest**
- Serviciul nu necesită baza de date — toate datele sunt trimise prin RabbitMQ
- Device ID-ul poate fi configurat în `application.properties` prin proprietatea `device.id`
- Intervalul de generare (10 secunde) este hardcodat în `DeviceDataSimulatorService` prin `@Scheduled(fixedRate = 10000)`