# Load Balancing Microservice

Microserviciu de load balancing pentru sistemul de energie, care distribuie măsurătorile de la dispozitive către multiple replici de procesare.

## Tehnologii

- **Java 17**
- **Spring Boot 3.3.3**
- **Spring AMQP** - pentru integrarea cu RabbitMQ
- **PostgreSQL** - pentru stocarea datelor
- **RabbitMQ** - pentru mesagerie asincronă
- **Maven** - pentru managementul dependențelor
- **Docker** - pentru containerizare

## Funcționalități

- **Distribuție măsurători**: Primește măsurători de la dispozitive prin RabbitMQ și le distribuie către multiple replici
- **Load Balancing**: Implementează algoritm round-robin pentru distribuția echilibrată a sarcinii
- **Configurabil**: Numărul de replici poate fi configurat prin variabila de mediu `LB_REPLICAS`

## Structura Proiectului

```
balancing-service/
├── src/
│   ├── main/
│   │   ├── java/com/example/balancingservice/
│   │   │   ├── BalancingApplication.java      # Clasa principală
│   │   │   ├── config/
│   │   │   │   └── RabbitMQConfig.java        # Configurație RabbitMQ
│   │   │   ├── entities/
│   │   │   │   └── Measurement.java          # Entitate pentru măsurători
│   │   │   └── services/
│   │   │       └── LoadBalancingService.java  # Serviciu de load balancing
│   │   └── resources/
│   │       └── application.properties         # Configurații aplicație
│   └── test/
├── Dockerfile
├── pom.xml
└── postman_collection.json
```

## Configurare

### Variabile de Mediu

Aplicația necesită următoarele variabile de mediu:

- `LB_REPLICAS` - Numărul de replici pentru distribuție (obligatoriu)
- `RABBITMQ_HOST` - Host-ul RabbitMQ (default: `rabbitmq`)
- `RABBITMQ_PORT` - Portul RabbitMQ (default: `5672`)
- `RABBITMQ_USER` - Utilizatorul RabbitMQ (default: `admin`)
- `RABBITMQ_PASS` - Parola RabbitMQ (default: `admin`)
- `database.ip` - IP-ul bazei de date PostgreSQL
- `database.port` - Portul bazei de date PostgreSQL
- `database.name` - Numele bazei de date
- `database.user` - Utilizatorul bazei de date
- `database.password` - Parola bazei de date

### Configurare RabbitMQ

Microserviciul folosește următoarele cozi și exchange-uri:

- **Exchange**: `sync.exchange` (Topic Exchange)
- **Coadă de intrare**: `device.measurements` - primește măsurătorile de la dispozitive
- **Cozi de ieșire**: `ingest.queue.1`, `ingest.queue.2`, ..., `ingest.queue.N` (unde N = LB_REPLICAS)
- **Routing keys**: `ingest.1`, `ingest.2`, ..., `ingest.N`

## Compilare și Rulare

### Rulare Locală

1. Asigură-te că ai instalat:
   - Java 17 sau superior
   - Maven 3.6+
   - PostgreSQL
   - RabbitMQ

2. Configurează variabilele de mediu necesare

3. Compilează proiectul:
```bash
cd balancing-service
mvn clean install
```


