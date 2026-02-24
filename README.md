# Event Processing System

## Изначальное ТЗ

### Требования к плагину:

1. Конфигурация пути к файлу:
   - Плагин должен принимать параметр для указания пути к JSON-файлу
   - Если путь не указан, использовать путь по умолчанию: ./events.json
2. Обработка JSON-файла:
   - Прочитать и распарсить JSON-файл, содержащий 3 объекта
   - Каждый объект содержит поле actionType (строка)
   - В зависимости от значения actionType выполнить:
     - Если actionType = "HTTP": отправить объект HTTP POST запросом на http://localhost:8080/api/events
     - Если actionType = "DB": записать объект в таблицу events БД
     - Если actionType = "KAFKA": отправить объект в топик events-topic
3. Интеграция с Cucumber:
   - Добавить BDD тесты с использованием Cucumber
   - Тесты должны покрывать все три сценария обработки (HTTP, DB, Kafka)
   - Реализовать заглушки для внешних сервисов

### Требования к проекту:
- Наличие README.md файла
- Результат представить либо в виде архива, либо ссылкой на GitHub

JSON-файл для обработки (events.json):
```json
[
  {
    "id": 1,
    "eventName": "User Registration",
    "timestamp": "2024-01-15T10:30:00Z",
    "actionType": "HTTP",
    "payload": {
      "userId": "user_123",
      "email": "test@example.com",
      "status": "active"
    }
  },
  {
    "id": 2,
    "eventName": "Payment Processed",
    "timestamp": "2024-01-15T11:45:00Z",
    "actionType": "DB",
    "payload": {
      "transactionId": "txn_789",
      "amount": 99.99,
      "currency": "USD",
      "status": "completed"
    }
  },
  {
    "id": 3,
    "eventName": "Order Shipped",
    "timestamp": "2024-01-15T14:20:00Z",
    "actionType": "KAFKA",
    "payload": {
      "orderId": "ord_456",
      "shippingMethod": "express",
      "trackingNumber": "TRK789012345",
      "estimatedDelivery": "2024-01-18"
    }
  }
]
```
Система для обработки событий из JSON-файлов с поддержкой HTTP, базы данных и Kafka.

## Что умеет

Читает события из JSON и обрабатывает их в зависимости от типа:

- HTTP — шлёт POST запрос
- DB — сохраняет в H2 базу
- KAFKA — отправляет в топик

## Как использовать

### Как Gradle плагин

```gradle
plugins {
    id 'org.example.event-processing' version '1.0-SNAPSHOT'
}

eventProcessing {
    eventsFile = "./events.json"
}
```

## Формат события

```json
{
  "id": 1,
  "eventName": "User Registration",
  "timestamp": "2024-01-15T10:30:00Z",
  "actionType": "HTTP",
  "payload": {
    "userId": "user_123",
    "email": "test@example.com"
  }
}
```

## Тесты

```java

@RunWith(Cucumber.class)
@CucumberOptions(
        features = "src/test/resources/features",
        glue = "org.example.steps",
        plugin = {"pretty", "html:target/cucumber-report"},
        tags = "@event_processing"
)
public class CucumberTestRunner {
}
```
Выбрать один из тегов: @event_processing @kafka @db @http

Для тестов используются заглушки (MockHttpService, MockDatabaseService, MockKafkaService), так что не нужно поднимать
реальные сервисы.

## Лицензия

MIT


