# AI working journal

### Setup
- Generated the project with Spring Initializr (Spring Boot 4, Java 21): Web, JPA, MySQL, Kafka, WebSocket, Security, Actuator, Lombok, SpringDoc. Added jjwt manually.
- Spring Boot 4 uses Jackson 3 (tools.jackson.*): AI code with com.fasterxml.jackson imports needs correcting.
- MySQL + ddl-auto: update (deliberate shortcut; production would use Flyway + validate).
- docker-compose: MySQL (port 3307, because local MySQL uses 3306), Kafka (KRaft, two listeners), Kafka UI.