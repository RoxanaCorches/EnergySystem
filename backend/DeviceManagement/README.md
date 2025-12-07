# Device Management Microservice

Un microserviciu Spring Boot pentru gestionarea dispozitivelor în sistemul de energie. Acest serviciu oferă API-uri REST pentru operațiuni CRUD pe dispozitive, asignarea dispozitivelor către utilizatori și sincronizarea cu serviciul de utilizatori prin RabbitMQ.



## Structura Proiectului

```
DeviceManagement/
├── device-service/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/example/deviceservice/
│   │   │   │   ├── config/
│   │   │   │   │   └── RabbitMQConfig.java         
│   │   │   │   │   ├── AssignController.java        
│   │   │   │   │   ├── DeviceController.java        
│   │   │   │   │   └── SyncUserController.java      
│   │   │   │   ├── dtos/
│   │   │   │   │   ├── DeviceDTO.java
│   │   │   │   │   ├── DeviceDetailsDTO.java
│   │   │   │   │   ├── UserDTO.java
│   │   │   │   │   └── ViewUsersDevicesDTO.java
│   │   │   │   ├── entities/
│   │   │   │   │   ├── Device.java
│   │   │   │   │   ├── UserD.java
│   │   │   │   │   └── UserDevice.java
│   │   │   │   ├── handlers/
│   │   │   │   │   └── RestExceptionHandler.java    
│   │   │   │   ├── repositories/
│   │   │   │   │   ├── DeviceRepository.java
│   │   │   │   │   ├── UserDeviceRepository.java
│   │   │   │   │   └── UserRepository.java
│   │   │   │   ├── services/
│   │   │   │   │   ├── DeviceService.java
│   │   │   │   │   ├── UserDeviceService.java
│   │   │   │   │   └── UserService.java
│   │   │   │   └── DeviceApplication.java
│   │   │   └── resources/
│   │   │       └── application.properties
│   │   └── test/
│   ├── Dockerfile
│   ├── pom.xml
│   ├── device-api.yaml                              
│   └── postman_collection.json                     
└── README.md
```

## Funcționalități

- **Operațiuni CRUD pe Dispozitive** - Creare, citire, actualizare și ștergere dispozitive
- **Asignare Dispozitive** - Asignare și deasignare dispozitive către/de la utilizatori
- **Sincronizare Utilizatori** - Sincronizare cu serviciul de utilizatori prin RabbitMQ
- **Relații Dispozitiv-Utilizator** - Vizualizare dispozitive asignate utilizatorilor
- **API RESTful** - Endpoint-uri REST standard cu coduri de status HTTP corespunzătoare
- **Gestionare Excepții** - Gestionare centralizată a excepțiilor cu răspunsuri personalizate
- **Integrare Bază de Date** - PostgreSQL cu JPA/Hibernate
- **Message Queue** - Integrare RabbitMQ pentru comunicare asincronă între microservicii

## Cerințe

- **Java JDK 21**
- **Maven 3.9+** (Maven wrapper inclus în proiect)
- **PostgreSQL** server (accesibil din aplicație)
- **RabbitMQ** server (pentru sincronizare utilizatori)
- **Docker** (opțional, pentru deployment containerizat)
- **Postman** (opțional, pentru testare API)

## Configurare

Toate setările importante se află în `device-service/src/main/resources/application.properties`. Acestea pot fi suprascrise prin variabile de mediu:

### Baza de Date (PostgreSQL)

| Proprietate         | Variabilă Mediu | Valoare Implicită |
| ------------------- | --------------- | ----------------- |
| `database.ip`       | `DB_IP`         | `postgres-device` |
| `database.port`     | `DB_PORT`       | `5433`            |
| `database.user`     | `DB_USER`       | `postgres`        |
| `database.password` | `DB_PASSWORD`   | `roxanna`         |
| `database.name`     | `DB_DBNAME`     | `device_database` |

URL JDBC efectiv:

```
jdbc:postgresql://${DB_IP}:${DB_PORT}/${DB_DBNAME}
```

> **Notă:** Hibernate este setat la `spring.jpa.hibernate.ddl-auto=update`, deci tabelele vor fi create/actualizate automat la prima rulare.

### RabbitMQ

| Proprietate                | Variabilă Mediu | Valoare Implicită |
| -------------------------- | --------------- | ----------------- |
| `spring.rabbitmq.host`     | `RABBITMQ_HOST` | `rabbitmq`        |
| `spring.rabbitmq.port`     | `RABBITMQ_PORT` | `5672`            |
| `spring.rabbitmq.username` | `RABBITMQ_USER` | `admin`           |
| `spring.rabbitmq.password` | `RABBITMQ_PASS` | `admin`           |

### Server

| Proprietate   | Variabilă Mediu | Valoare Implicită |
| ------------- | --------------- | ----------------- |
| `server.port` | `PORT`          | `8081`            |

## Rulare

### Rulare Locală

Din directorul `device-service/`, rulați cu Maven Wrapper:

**Windows (PowerShell):**

```powershell
# 1) Setare variabile de mediu (dacă este necesar)
$env:DB_IP="localhost"
$env:DB_PORT="5433"
$env:DB_USER="postgres"
$env:DB_PASSWORD="roxanna"
$env:DB_DBNAME="device_database"
$env:RABBITMQ_HOST="localhost"
$env:RABBITMQ_PORT="5672"
$env:RABBITMQ_USER="admin"
$env:RABBITMQ_PASS="admin"
$env:PORT="8081"

# 2) Pornire aplicație
.\mvnw.cmd spring-boot:run
```

Aplicația va porni pe: **http://localhost:8081**


## Docker

### Construire și Rulare

```bash
cd device-service

# Construire imagine
docker build -t device-service .

# Rulare container
docker run -p 8081:8081 \
  -e DB_IP=postgres-device \
  -e DB_PORT=5433 \
  -e DB_USER=postgres \
  -e DB_PASSWORD=roxanna \
  -e DB_DBNAME=device_database \
  -e RABBITMQ_HOST=rabbitmq \
  -e RABBITMQ_PORT=5672 \
  -e RABBITMQ_USER=admin \
  -e RABBITMQ_PASS=admin \
  device-service
```

## API Endpoints

Serviciul Device oferă următoarele endpoint-uri REST:

### Gestionare Dispozitive

#### `GET /devices`

Returnează lista tuturor dispozitivelor.

**Răspuns:** `200 OK`

```json
[
  {
    "id": "uuid",
    "name": "Device Name",
    "description": "Device Description",
    "maxConsumption": 100.0
  }
]
```

#### `POST /devices`

Creează un dispozitiv nou.

**Request Body:**

```json
{
  "name": "Device Name",
  "description": "Device Description",
  "maxConsumption": 100.0
}
```

**Răspuns:** `201 Created` (cu header `Location`)

#### `GET /devices/{id}`

Returnează un dispozitiv după ID (UUID).

**Răspuns:** `200 OK` sau `404 Not Found`

#### `PUT /devices/{id}`

Actualizează un dispozitiv existent.

**Request Body:**

```json
{
  "name": "Updated Name",
  "description": "Updated Description",
  "maxConsumption": 150.0
}
```

**Răspuns:** `200 OK` sau `404 Not Found`

#### `DELETE /devices/{id}`

Șterge un dispozitiv după ID.

**Răspuns:** `200 OK`, `404 Not Found` sau `500 Internal Server Error`

### Asignare Dispozitive

#### `POST /sync/assign/{userId}/{deviceId}`

Asignează un dispozitiv unui utilizator.

**Răspuns:** `200 OK`

#### `DELETE /sync/assign/{userId}/{deviceId}`

Deasignează un dispozitiv de la un utilizator.

**Răspuns:** `200 OK` sau `400 Bad Request`

#### `GET /sync/assign/user/{userId}`

Returnează toate dispozitivele asignate unui utilizator.

**Răspuns:** `200 OK`

```json
[
  {
    "id": "uuid",
    "name": "Device Name",
    "description": "Device Description",
    "maxConsumption": 100.0
  }
]
```

#### `GET /sync/assign/allUsersDevices`

Returnează toate dispozitivele asignate pentru toți utilizatorii.

**Răspuns:** `200 OK`


### Sincronizare Utilizatori

#### `GET /sync/users`

Returnează lista tuturor utilizatorilor (pentru sincronizare).

**Răspuns:** `200 OK`

#### `POST /sync/users`

Creează un utilizator (pentru sincronizare).

**Request Body:**

```json
{
  "id": "uuid",
  "name": "User Name",
  "username": "username",
  "email": "user@example.com"
}
```

**Răspuns:** `200 OK`

#### `PUT /sync/users/{id}`

Actualizează un utilizator (pentru sincronizare).

**Răspuns:** `200 OK`

#### `DELETE /sync/users/{id}`

Șterge un utilizator (pentru sincronizare).

**Răspuns:** `200 OK`

### Documentație API

Specificația completă OpenAPI 3.0.3 este disponibilă în `device-service/device-api.yaml`.

## RabbitMQ Integration

Serviciul folosește RabbitMQ pentru sincronizarea utilizatorilor cu alte microservicii.

### Exchange și Queue-uri

- **Exchange:** `sync.exchange` (Topic Exchange)

### Consumator (Device Service)

Serviciul ascultă următoarele evenimente de la serviciul de utilizatori:

- **Queue:** `device.user.created.queue`

  - **Routing Key:** `device.userCreated`
  - **Acțiune:** Creează utilizator local când este creat în serviciul de utilizatori

- **Queue:** `device.user.updated.queue`

  - **Routing Key:** `device.userUpdated`
  - **Acțiune:** Actualizează utilizator local când este actualizat în serviciul de utilizatori

- **Queue:** `device.user.deleted.queue`
  - **Routing Key:** `device.userDeleted`
  - **Acțiune:** Șterge utilizator local când este șters din serviciul de utilizatori

### Producător (Device Service)

Serviciul poate publica evenimente către alte microservicii:

- **Routing Key:** `monitoring.deviceCreated`
  - **Acțiune:** Notifică serviciul de monitoring când un dispozitiv este creat

### Configurare RabbitMQ

Configurația RabbitMQ se află în `RabbitMQConfig.java` și folosește:

- **Jackson2JsonMessageConverter** pentru serializare/deserializare JSON
- **TopicExchange** pentru routing flexibil
- **Durable queues** pentru persistență

## Testare

### Testare cu Postman

1. Creați/autentificați-vă în contul **Postman**
2. **Importați** fișierul colecției: `device-service/postman_collection.json`
3. În Postman, verificați variabilele colecției:
   - `baseUrl` → `http://localhost:8081`
   - `resource` → `devices`
4. Rulați request-urile în ordine (colecția include teste care rețin `deviceId` după creare)

### Testare Manuală

Puteți testa endpoint-urile folosind `curl`:

```bash
# Obține toate dispozitivele
curl http://localhost:8081/devices

# Creează un dispozitiv
curl -X POST http://localhost:8081/devices \
  -H "Content-Type: application/json" \
  -d '{"name":"Test Device","description":"Test","maxConsumption":50.0}'
```

## Tehnologii Utilizate

- **Spring Boot 3.3.4** - Framework Java
- **Java 21** - Limbaj de programare
- **PostgreSQL** - Bază de date relațională
- **JPA/Hibernate** - ORM pentru accesul la date
- **RabbitMQ** - Message broker pentru comunicare asincronă
- **Maven** - Management dependențe
- **Docker** - Containerizare
- **Lombok** - Reducere boilerplate code
- **Jackson** - Serializare/deserializare JSON

## Integrare cu Alte Servicii

Serviciul se integrează cu:

- **User Service** - prin RabbitMQ pentru sincronizare utilizatori
- **Monitoring Service** - prin RabbitMQ pentru notificări despre dispozitive (opțional)

---

