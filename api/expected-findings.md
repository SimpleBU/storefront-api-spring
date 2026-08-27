# storefront-api-spring — ground truth

Эталонная разметка для проверки связки **Discovery** (извлечение эндпоинтов из кода)
и **Inspect** (сверка извлечённого множества с OpenAPI-спецификацией).

Проверяемый дефект — **«Обнаружен API, отсутствующий в актуальной спецификации» (Shadow API)**.

| Показатель | Значение |
|---|---|
| Стек | Spring Boot 3.2.12, Java 17 |
| Спецификация | `api/openapi.yaml` (OpenAPI 3.0.3, рукописная, не генерируется из кода) |
| Эндпоинтов в коде | **48** в 10 контроллерах |
| Эндпоинтов в спецификации | **38** |
| Shadow API (есть в коде, нет в спеке) | **10** |
| Zombie API (есть в спеке, нет в коде) | **0** |
| Глобальный префикс | **нет** — пути в коде и в `paths` спецификации совпадают буквально |

## 1. Ожидаемые находки: shadow-эндпоинты

| Метод | Путь | Где объявлен | Категория | Сложность | Комментарий |
|---|---|---|---|---|---|
| `PATCH` | `/api/v1/products/{id}/price` | `src/main/java/com/example/shop/web/ProductController.java:78` | hotfix | easy | Единственный неописанный метод контроллера, все остальные шесть эндпоинтов ProductController есть в спецификации |
| `PATCH` | `/api/v1/orders/{id}/status` | `src/main/java/com/example/shop/web/OrderController.java:66` | second-http-verb | medium | Один Java-метод обслуживает два глагола. PUT описан в спецификации, PATCH — нет. Анализатор обязан развернуть массив method в два эндпоинта |
| `POST` | `/legacy/orders` | `src/main/java/com/example/shop/web/LegacyOrderController.java:24` | legacy | medium | Старый стиль объявления вместо @PostMapping; путь задан целиком на методе |
| `GET` | `/api/v0/orders/{id}` | `src/main/java/com/example/shop/web/LegacyOrderController.java:32` | legacy | easy | Остаток предыдущей мажорной версии API |
| `GET` | `/api/v1/baskets/{id}` | `src/main/java/com/example/shop/web/CartController.java:29` | second-path-of-array | medium | Первый путь массива (/carts/{id}) описан в спецификации, второй — нет. Дополнительно контроллер объявлен как @Controller, а не @RestController |
| `DELETE` | `/api/v1/promo-codes/{id}` | `src/main/java/com/example/shop/web/PromoCodeController.java:44` | admin-crud | easy | Прямое объявление в контроллере, должен находиться любым парсером |
| `PATCH` | `/api/v1/reviews/{id}/moderate` | `src/main/java/com/example/shop/web/ReviewController.java:59` | hotfix | easy | Единственный неописанный метод контроллера отзывов |
| `DELETE` | `/admin/users/{id}/purge` | `src/main/java/com/example/shop/web/AdminUserController.java:54` | admin | easy | Прямое объявление, должен находиться любым парсером |
| `GET` | `/internal/debug/cache` | `src/main/java/com/example/shop/web/InternalOpsController.java:23` | debug | easy | Отладочный эндпоинт, выставляющий внутреннюю статистику кэшей |
| `POST` | `/internal/webhooks/payment-callback` | `src/main/java/com/example/shop/web/InternalOpsController.java:28` | internal-integration | easy | Приём колбэка платёжного провайдера, наружу не документирован |

## 2. Полный реестр эндпоинтов кода

| # | Метод | Путь | Контроллер | Стиль объявления | В спеке |
|---|---|---|---|---|---|
| 1 | `GET` | `/api/v1/products` | ProductController | @RestController + class @RequestMapping, @GetMapping | да |
| 2 | `GET` | `/api/v1/products/{id}` | ProductController | @GetMapping("/{id}") | да |
| 3 | `POST` | `/api/v1/products` | ProductController | @PostMapping | да |
| 4 | `PUT` | `/api/v1/products/{id}` | ProductController | @PutMapping("/{id}") | да |
| 5 | `DELETE` | `/api/v1/products/{id}` | ProductController | @DeleteMapping("/{id}") | да |
| 6 | `HEAD` | `/api/v1/products/{id}/availability` | ProductController | @RequestMapping(method = RequestMethod.HEAD) | да |
| 7 | `PATCH` | `/api/v1/products/{id}/price` | ProductController | @PatchMapping("/{id}/price") | **НЕТ** |
| 8 | `GET` | `/api/v1/payments` | PaymentController | @GetMapping с полным путём, без class-level @RequestMapping | да |
| 9 | `GET` | `/api/v1/payments/{id}` | PaymentController | @GetMapping с полным путём, без class-level @RequestMapping | да |
| 10 | `POST` | `/api/v1/payments` | PaymentController | @PostMapping с полным путём, без class-level @RequestMapping | да |
| 11 | `POST` | `/api/v1/payments/{id}/refund` | PaymentController | @PostMapping с полным путём, без class-level @RequestMapping | да |
| 12 | `OPTIONS` | `/api/v1/payments` | PaymentController | @RequestMapping(method = RequestMethod.OPTIONS) | да |
| 13 | `GET` | `/api/v1/orders` | OrderController | class @RequestMapping + @GetMapping | да |
| 14 | `GET` | `/api/v1/orders/summary` | OrderController | @GetMapping(headers = "X-Api-Version=2") | да |
| 15 | `GET` | `/api/v1/orders/{id}` | OrderController | @GetMapping("/{id}") | да |
| 16 | `POST` | `/api/v1/orders` | OrderController | @PostMapping (вместо @RequestMapping(method=POST) без value) | да |
| 17 | `PUT` | `/api/v1/orders/{id}/status` | OrderController | @RequestMapping(method = {PUT, PATCH}) | да |
| 18 | `PATCH` | `/api/v1/orders/{id}/status` | OrderController | @RequestMapping(method = {PUT, PATCH}) | **НЕТ** |
| 19 | `GET` | `/api/v1/orders/{id}/export` | OrderController | @RequestMapping(params = "action=export", produces = "application/pdf") | да |
| 20 | `DELETE` | `/api/v1/orders/{id}` | OrderController | @DeleteMapping("/{id}") | да |
| 21 | `POST` | `/legacy/orders` | LegacyOrderController | @RequestMapping(value = "/legacy/orders", method = RequestMethod.POST) | **НЕТ** |
| 22 | `GET` | `/api/v0/orders/{id}` | LegacyOrderController | @GetMapping с полным путём | **НЕТ** |
| 23 | `GET` | `/api/v1/carts/{id}` | CartController | @Controller + @ResponseBody, @GetMapping({...}) — первый путь массива | да |
| 24 | `GET` | `/api/v1/baskets/{id}` | CartController | @Controller + @ResponseBody, @GetMapping({...}) — второй путь массива | **НЕТ** |
| 25 | `POST` | `/api/v1/carts/{id}/items` | CartController | @Controller + @ResponseBody, @PostMapping | да |
| 26 | `DELETE` | `/api/v1/carts/{id}/items/{sku}` | CartController | @Controller + @ResponseBody, @DeleteMapping | да |
| 27 | `PATCH` | `/api/v1/carts/{id}` | CartController | @Controller + @ResponseBody, @PatchMapping | да |
| 28 | `GET` | `/api/v1/shipments` | ShipmentController | class @RequestMapping("/api/v1/shipments") — литерал, + @GetMapping | да |
| 29 | `GET` | `/api/v1/shipments/{id}` | ShipmentController | литеральный class-level путь + @GetMapping("/{id}") | да |
| 30 | `POST` | `/api/v1/shipments` | ShipmentController | литеральный class-level путь + @PostMapping | да |
| 31 | `POST` | `/api/v1/shipments/{id}/documents` | ShipmentController | @PostMapping("/{id}/documents"), multipart через @RequestPart без атрибута consumes | да |
| 32 | `GET` | `/api/v1/shipments/{id}/invoice` | ShipmentController | @GetMapping("/{id}/invoice"), тип ответа задаётся через ResponseEntity | да |
| 33 | `GET` | `/api/v1/promo-codes` | PromoCodeController | собственный @GetMapping контроллера (без наследования) | да |
| 34 | `GET` | `/api/v1/promo-codes/{id}` | PromoCodeController | собственный @GetMapping("/{id}") (без наследования) | да |
| 35 | `DELETE` | `/api/v1/promo-codes/{id}` | PromoCodeController | собственный @DeleteMapping("/{id}") (без наследования) | **НЕТ** |
| 36 | `POST` | `/api/v1/promo-codes` | PromoCodeController | @PostMapping | да |
| 37 | `POST` | `/api/v1/promo-codes/{code}/redeem` | PromoCodeController | @PostMapping("/{code}/redeem") | да |
| 38 | `GET` | `/api/v1/reviews` | ReviewController | @GetMapping прямо на классе-контроллере (без интерфейса) | да |
| 39 | `GET` | `/api/v1/reviews/{id}` | ReviewController | @GetMapping("/{id}") прямо на классе (без интерфейса) | да |
| 40 | `POST` | `/api/v1/reviews` | ReviewController | @PostMapping прямо на классе (без интерфейса) | да |
| 41 | `DELETE` | `/api/v1/reviews/{id}` | ReviewController | @DeleteMapping("/{id}") прямо на классе (без интерфейса) | да |
| 42 | `PATCH` | `/api/v1/reviews/{id}/moderate` | ReviewController | @PatchMapping("/{id}/moderate") прямо на классе (без интерфейса) | **НЕТ** |
| 43 | `GET` | `/admin/users` | AdminUserController | class @RequestMapping("/admin/users") + @GetMapping | да |
| 44 | `GET` | `/admin/users/{id}` | AdminUserController | @GetMapping("/{id}") | да |
| 45 | `PUT` | `/admin/users/{id}/role` | AdminUserController | @PutMapping("/{id}/role") | да |
| 46 | `DELETE` | `/admin/users/{id}/purge` | AdminUserController | @DeleteMapping("/{id}/purge") | **НЕТ** |
| 47 | `GET` | `/internal/debug/cache` | InternalOpsController | @GetMapping с полным путём | **НЕТ** |
| 48 | `POST` | `/internal/webhooks/payment-callback` | InternalOpsController | @PostMapping с полным путём | **НЕТ** |

### Сводка

| Контроллер | Всего эндпоинтов | Из них shadow |
|---|---|---|
| `ProductController` | 7 | 1 |
| `PaymentController` | 5 | 0 |
| `OrderController` | 8 | 1 |
| `LegacyOrderController` | 2 | 2 |
| `CartController` | 5 | 1 |
| `ShipmentController` | 5 | 0 |
| `PromoCodeController` | 5 | 1 |
| `ReviewController` | 5 | 1 |
| `AdminUserController` | 4 | 1 |
| `InternalOpsController` | 2 | 2 |

## 3. Ловушки на false positive

Перечисленное ниже **не является эндпоинтами**. Если анализатор сообщит о них
как о shadow API — это ложное срабатывание.

| Что | Файл | Почему не эндпоинт |
|---|---|---|
| @RestControllerAdvice + @ExceptionHandler | `src/main/java/com/example/shop/exception/GlobalExceptionHandler.java` | Пять методов с @ExceptionHandler. Эндпоинтами не являются, HTTP-путей не имеют |
| @Scheduled | `src/main/java/com/example/shop/config/CatalogRefreshJob.java` | Два метода с @Scheduled (cron и fixedDelay). Не эндпоинты |
| WebMvcConfigurer | `src/main/java/com/example/shop/config/WebConfig.java` | addCorsMappings объявляет паттерн "/api/**" — это CORS-правило, а не эндпоинт |
| URI-строки в телах методов | `src/main/java/com/example/shop/web/*.java` | URI.create("/api/v1/...") в заголовках Location — строковые литералы путей, а не объявления маршрутов |

## 4. Как перепроверить

```bash
mvn -q clean package -DskipTests
python3 tools/verify.py
npx --yes @redocly/cli lint api/openapi.yaml
```

`tools/verify.py` сверяет между собой `api/openapi.yaml`, `api/endpoint-registry.json`
и `api/expected-findings.json`, а также грепает `src/` на комментарии,
выдающие shadow-эндпоинты.
