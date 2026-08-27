# storefront-api-spring

Тестовый стенд для проверки связки **Discovery** (извлечение HTTP-эндпоинтов из исходников)
и **Inspect** (сверка извлечённого множества с OpenAPI-спецификацией).

Проверяемый дефект — **«Обнаружен API, отсутствующий в актуальной спецификации» (Shadow API)**.

Доменная область — витрина интернет-магазина: каталог, корзины, заказы, платежи, доставка,
отзывы, промокоды, пользователи и админка.

| | |
|---|---|
| Spring Boot | 3.2.12 (Spring MVC, `jakarta.*`) |
| Java | 17 (`maven.compiler.release=17`) |
| Зависимости | `spring-boot-starter-web`, `spring-boot-starter-validation` — и всё |
| Хранилище | in-memory `ConcurrentHashMap` в `@Service`-бинах, данные-заглушки |
| Глобальный префикс | нет — пути в коде и в `paths` спецификации совпадают буквально |
| Эндпоинтов в коде | **48** в 10 контроллерах |
| Эндпоинтов в спецификации | **38** |
| Shadow API | **10** |
| Zombie API | **0** |

Специально **не** подключены: springdoc-openapi, swagger-annotations, Lombok, MapStruct,
Spring Security, любая БД. Спецификация написана руками и лежит в `api/openapi.yaml`;
на сборке она не генерируется и рантайм её не перетирает.

## Способы объявления эндпоинтов

Стенд покрывает разные стили, чтобы проверить полноту извлечения:

| Приём | Где |
|---|---|
| `@RestController` + class-level `@RequestMapping` + `@GetMapping("/{id}")` | `ProductController` |
| Контроллер **без** class-level `@RequestMapping`, полный путь в каждом методе | `PaymentController` |
| Старый стиль `@RequestMapping(value = ..., method = RequestMethod.POST)` | `LegacyOrderController` |
| Массив путей `@GetMapping({"/carts/{id}", "/baskets/{id}"})` | `CartController` |
| Массив глаголов `@RequestMapping(method = {PUT, PATCH})` | `OrderController` |
| `@Controller` + `@ResponseBody` на методах вместо `@RestController` | `CartController` |
| `params = "action=export"` и `headers = "X-Api-Version=2"` | `OrderController` |
| Явные `HEAD` и `OPTIONS` | `ProductController`, `PaymentController` |
| Загрузка файла через `@RequestPart` | `ShipmentController` |

Ловушки на false positive: `@RestControllerAdvice` + `@ExceptionHandler`
(`GlobalExceptionHandler`), `@Scheduled` (`CatalogRefreshJob`), `WebMvcConfigurer`
(`WebConfig`). Эндпоинтами они не являются.

## Структура

```
storefront-api-spring/
├── pom.xml
├── api/
│   ├── openapi.yaml                 OpenAPI 3.0.3, рукописная, 38 операций
│   ├── openapi.dereferenced.yaml    то же без единого $ref
│   ├── endpoint-registry.json       реестр всех 48 эндпоинтов кода
│   ├── expected-findings.json       ground truth: 10 shadow-эндпоинтов
│   └── expected-findings.md         полная таблица + разбор ловушек
├── tools/verify.py                  сверка спеки, реестра и ground truth
└── src/main/java/com/example/shop/
    ├── web/          10 контроллеров
    ├── dto/          DTO-записи с jakarta-валидацией и enum'ами
    ├── service/      in-memory сервисы
    ├── model/        внутренние типы
    ├── config/       WebConfig, CatalogRefreshJob
    └── exception/    доменные исключения + @RestControllerAdvice
```

**Скармливайте анализатору ровно один файл спецификации.** Если подхватить и
`openapi.yaml`, и `openapi.dereferenced.yaml`, находки удвоятся.

## Сборка и проверка

```bash
mvn -q clean package -DskipTests
```

```bash
python3 tools/verify.py
```

```bash
npx --yes @redocly/cli lint api/openapi.yaml
```

`verify.py` требует PyYAML и проверяет, что каждая операция спецификации присутствует
в реестре (нет zombie API), что число shadow-эндпоинтов равно
`totalEndpointsInCode - totalEndpointsInSpec`, что ни один shadow-эндпоинт не описан
в спецификации и что в `src/` нет комментариев, выдающих shadow-эндпоинты.

## Ожидаемый результат анализатора

Ровно **10** находок «Shadow API» — полный список с файлом, строкой, стилем объявления,
категорией и сложностью в [api/expected-findings.md](api/expected-findings.md).
