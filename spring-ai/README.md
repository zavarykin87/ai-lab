обычная сборка проекта : `mvn clean install`

запуск интеграционных тестов: `mvn -Pintegration test`

запуск интеграционных тестов с полной сборкой: `mvn -Pintegration clean install`

### Текущая погода

Инструмент `getCurrentWeather` доступен в обычном и потоковом чате. Например, отправьте запрос «Какая сейчас погода в Москве, Россия?». Инструмент использует публичный API [Open-Meteo](https://open-meteo.com/) и требует доступа к интернету.

```sh
curl http://localhost:8080/api/chat \
  -H 'Content-Type: application/json' \
  -d '{"conversationId":"weather-demo","message":"Какая сейчас погода в Москве, Россия?"}'
```
