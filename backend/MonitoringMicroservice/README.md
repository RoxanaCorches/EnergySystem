# Monitoring Microservice

Microserviciu de monitorizare a consumului de energie construit cu Spring Boot, care preia măsurători de la dispozitive prin RabbitMQ, agreghează datele pe bază orară și oferă API REST pentru interogarea consumului zilnic. Face parte din sistemul EnergySystem.

## Descriere

Monitoring Microservice este responsabil pentru:

- **Consumarea măsurătorilor** de la dispozitive prin coada RabbitMQ `device.measurements`
- **Agregarea măsurătorilor** pe bază orară (consum total kWh per oră per dispozitiv)
- **Stocarea datelor** agregate în baza de date PostgreSQL
- **Oferirea API-ului REST** pentru interogarea consumului zilnic pe dispozitiv

## Structura Proiectului

```
monitoring-service/
├── src
│   ├── main
│   │   ├── java
│   │   │   └── com
│   │   │       └── example
│   │   │           └── monitoringservice
│   │   │               ├── MonitoringApplication.java
│   │   │               ├── config
│   │   │               │   └── RabbitMQ.java
│   │   │               ├── controller
│   │   │               │   └── MonitoringController.java
│   │   │               ├── dtos
│   │   │               │   ├── DeviceDTO.java
│   │   │               │   ├── HourlyEnergyConsumptionDTO.java
│   │   │               │   ├── MeasurementDTO.java
│   │   │               │
│   │   │               ├── entities
│   │   │               │   ├── Device.java
│   │   │               │   ├── HourlyEnergyConsumption.java
│   │   │               │   └── Monitoring.java
│   │   │               ├── repositories
│   │   │               │   ├── DeviceRepository.java
│   │   │               │   └── HourlyConsumptionRepository.java
│   │   │               └── services
│   │   │                   ├── DeviceService.java
│   │   │                   ├── MeasurementConsumer.java
│   │   │                   └── MonitoringService.java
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
- **`postman_collection.json`** — Colecție Postman pentru testare
- **`pom.xml`** — Proiect Maven cu Spring Boot 3.3.3 și Java 17
- **`Dockerfile`** — Configurație Docker pentru containerizare

## Tehnologii Utilizate

- **Spring Boot 3.3.3** — Framework Java
- **Java 17** — Versiunea Java
- **PostgreSQL** — Baza de date pentru stocarea consumului agregat
- **RabbitMQ** — Message broker pentru comunicare asincronă
- **Spring Data JPA** — Persistența datelor
- **Maven** — Management dependențe
- **Docker** — Containerizare

## Cerințe

- **Java JDK 17** sau superior
- **PostgreSQL** server accesibil de la aplicație (configurabil în `application.properties`)
- **RabbitMQ** server accesibil (configurabil în `application.properties`)
- **Maven** (inclus în proiect prin Maven Wrapper)

## Baza de Date (PostgreSQL)

Aplicația așteaptă ca baza de date PostgreSQL să existe deja. Valorile implicite de conexiune:

```
DB_IP=postgres-monitoring
DB_PORT=5433
DB_USER=postgres
DB_PASSWORD=roxanna
DB_DBNAME=monitoring_database
```

> **Notă:** Hibernate este configurat cu `spring.jpa.hibernate.ddl-auto=update`, astfel încât tabelele vor fi create/actualizate automat la prima rulare.

## RabbitMQ

Serviciul se conectează la RabbitMQ pentru a consuma măsurători. Configurarea implicită:

```
RABBITMQ_HOST=rabbitmq
RABBITMQ_PORT=5672
RABBITMQ_USER=admin
RABBITMQ_PASS=admin
```

### Cozi Utilizate

- **`device.measurements`** — Coadă pentru primirea măsurătorilor de la dispozitive
- **`monitoring.device.created.queue`** — Coadă pentru notificări despre dispozitive noi create

### Exchange

- **`sync.exchange`** — Topic exchange pentru rutarea mesajelor

## Configurare

Toate setările importante sunt în `src/main/resources/application.properties` și pot fi suprascrise prin variabile de mediu:

| Scop              | Proprietate                | Variabilă Mediu | Implicit              |
| ----------------- | -------------------------- | --------------- | --------------------- |
| DB host           | `database.ip`              | `DB_IP`         | `postgres-monitoring` |
| DB port           | `database.port`            | `DB_PORT`       | `5433`                |
| DB user           | `database.user`            | `DB_USER`       | `postgres`            |
| DB password       | `database.password`        | `DB_PASSWORD`   | `roxanna`             |
| DB name           | `database.name`            | `DB_DBNAME`     | `monitoring_database` |
| HTTP port         | `server.port`              | `PORT`          | `8084`                |
| RabbitMQ host     | `spring.rabbitmq.host`     | `RABBITMQ_HOST` | `rabbitmq`            |
| RabbitMQ port     | `spring.rabbitmq.port`     | `RABBITMQ_PORT` | `5672`                |
| RabbitMQ username | `spring.rabbitmq.username` | `RABBITMQ_USER` | `admin`               |
| RabbitMQ password | `spring.rabbitmq.password` | `RABBITMQ_PASS` | `admin`               |

URL-ul efectiv JDBC:

```
jdbc:postgresql://${DB_IP}:${DB_PORT}/${DB_DBNAME}
```

## Cum se Rulează

Din directorul rădăcină al proiectului (`monitoring-service/`), rulează cu Maven Wrapper:

### Windows (PowerShell)

```powershell
# 1) Setează variabilele de mediu dacă ai nevoie de valori non-implicite
$env:DB_IP="localhost"
$env:DB_PORT="5433"
$env:DB_USER="postgres"
$env:DB_PASSWORD="roxanna"
$env:DB_DBNAME="monitoring_database"
$env:RABBITMQ_HOST="localhost"
$env:RABBITMQ_PORT="5672"
$env:RABBITMQ_USER="admin"
$env:RABBITMQ_PASS="admin"
$env:PORT="8084"

# 2) Pornește aplicația
.\mvnw.cmd spring-boot:run
```



## API Endpoints

### 1. Obține Consumul Zilnic pe Dispozitiv

**GET** `/monitoring/{deviceId}/day?date={date}`

Returnează lista consumurilor orare pentru un dispozitiv într-o zi specificată.

**Parametri:**

- `deviceId` (path) — UUID-ul dispozitivului
- `date` (query) — Data în format ISO (ex: `2024-01-15`)



## Testare cu Postman

1. Creează/autentifică-te în contul tău **Postman**
2. **Importă** fișierul colecției: `postman_collection.json`
3. În Postman, verifică variabilele colecției:
   - `baseUrl` → `http://localhost:8084`
   - `resource` → `monitoring`
4. Rulează request-urile pentru a testa endpoint-urile

## Unde Rulează

Aplicația se conectează implicit la portul **8084** pe mașina gazdă. Portul poate fi configurat prin variabila de mediu `PORT`.


