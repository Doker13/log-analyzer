# Nginx Logs Analyzer CLI

**Nginx Logs Analyzer CLI** — это консольное Java-приложение для анализа логов сервера Nginx.  
Программа позволяет собирать статистику о запросах, размерах ответов, распределении по датам, частоте кодов ответов и других метрик из логов Nginx.  
Результаты могут быть сохранены в различных форматах: JSON, MD и ADOC.

---

## Описание проекта

Данное CLI-приложение предоставляет возможность анализировать логи Nginx с целью сбора статистики о запросах и ответах от сервера.  
Программа написана на **Java** и использует библиотеку **[picocli](https://picocli.info/)** для реализации интерфейса командной строки.

---

## Функциональность

- Подсчёт общего количества запросов.
- Расчёт среднего и максимального размера ответа от сервера.
- Вычисление 95% перцентиля размера ответа.
- Частота встречаемых HTTP-ответов (коды ответов).
- Топ-10 наиболее часто запрашиваемых ресурсов.
- Распределение запросов по датам (в процентном соотношении от общего числа).
- Анализ уникальных используемых протоколов (HTTP/1, HTTP/2 и другие).
- Поддержка вывода в формате JSON, MD и ADOC.

---

## Сборка и запуск

### Требования

- **Java 24**
- **Maven 3.9+**

Сборка проекта

```bash
mvn clean package
```

Запуск

```bash
java -jar target/hw3-logs-1.0.jar
```

---

## Использование CLI

**Синтаксис:**

```bash
java -jar hw3-logs-1.0.jar -p <input_paths> -o <output_path> -fmt <format> -f <from_date> -t <to_date>
```

**Параметры:**

| Ключ             | Описание                                                  | Обязательный |
|------------------|-----------------------------------------------------------|--------------|
| `-p, --path`     | Путь к файлам логов                                       | ДА           |
| `-o, --output`   | Путь к выходному файлу для сохранения результатов анализа | ДА           |
| `-fmt, --format` | Формат выходного файла (`json`, `md`, `adoc`)             | ДА           |
| `-f, --from`     | Начальная дата для фильтрации данных                      | НЕТ          |
| `-t, --to`       | Конечная дата для фильтрации данных                       | НЕТ          |

Параметр `-p` может принимать:
- Локальные пути к файлам логов, например, `/var/log/nginx/access.log`.
- Паттерны glob, такие как `/var/log/nginx/*.log`, для выбора нескольких файлов.
- Пути к удалённым файлам.
- Список путей (локальных или удалённых), разделённых запятыми.

---

## Формат выходных данных

Программа сохраняет результаты анализа в форматах JSON, MD или ADOC. Cхема для JSON:

```JSON
{
    "$schema": "http://json-schema.org/draft-04/schema#",
    "type": "object",
    "properties": {
        "files": {
            "type": "array",
            "items": [
                {
                    "type": "string"
                }
            ]
        },
        "totalRequestsCount": {
            "type": "integer"
        },
        "responseSizeInBytes": {
            "type": "object",
            "properties": {
                "average": {
                    "type": "number",
                    "multipleOf": 0.01
                },
                "max": {
                    "type": "number",
                    "multipleOf": 0.01
                },
                "p95": {
                    "type": "number",
                    "multipleOf": 0.01
                }
            },
            "required": [
                "average",
                "max",
                "p95"
            ]
        },
        "resources": {
            "type": "array",
            "items": [
                {
                    "type": "object",
                    "properties": {
                        "resource": {
                            "type": "string"
                        },
                        "totalRequestsCount": {
                            "type": "integer"
                        }
                    },
                    "required": [
                        "resource",
                        "totalRequestsCount"
                    ]
                }
            ]
        },
        "responseCodes": {
            "type": "array",
            "items": [
                {
                    "type": "object",
                    "properties": {
                        "code": {
                            "type": "integer"
                        },
                        "totalResponsesCount": {
                            "type": "integer"
                        }
                    },
                    "required": [
                        "code",
                        "totalResponsesCount"
                    ]
                }
            ]
        },
        "requestsPerDate": {
            "type": "array",
            "items": [
                {
                    "type": "object",
                    "properties": {
                        "date": {
                            "type": "string"
                        },
                        "weekday": {
                            "type": "string"
                        },
                        "totalRequestsCount": {
                            "type": "integer"
                        },
                        "totalRequestsPercentage": {
                            "type": "number",
                            "multipleOf": 0.01
                        }
                    },
                    "required": [
                        "date",
                        "weekday",
                        "totalRequestsCount",
                        "totalRequestsPercentage"
                    ]
                }
            ]
        },
        "uniqueProtocols": {
            "type": "array",
            "items": [
                {
                    "type": "string"
                }
            ]
        }
    },
    "required": [
        "files",
        "totalRequestsCount",
        "responseSizeInBytes",
        "resources",
        "responseCodes"
    ]
}
```

---

## Пример использования

### Анализ логов в формате JSON из двух файлов

```bash
java -jar hw3-logs-1.0.jar -p -p /path/to/log1,/path/to/log2 -o output.json -fmt json
```

### Анализ логов с фильтрацией по дате и сохранением в формате Markdown

```bash
java -jar hw3-logs-1.0.jar -p /logs/access.log -o output.md -fmt md -f "2023-10-01T00:00:00" -t "2023-10-31T23:59:59"
```

---

## Структура результатов

Структура результатов JSON:

- **files**: Список файлов логов, использованных для анализа.
- **totalRequestsCount**: Общее количество запросов.
- **responseSizeInBytes**: Средний, максимальный и 95-й перцентиль размера ответа.
- **resources**: Топ-10 наиболее запрашиваемых ресурсов.
- **responseCodes**: Частота встречаемых кодов ответов.
- **requestsPerDate**: Распределение запросов по датам.
- **uniqueProtocols**: Уникальные использованные протоколы (например, HTTP/1, HTTP/2).

---

## Пример вывода результатов

![JSON](img/img_json.png)
![MARKDOWN](img/img_md.png)
![ADOC](img/img_ad_1.png)
![ADOC](img/img_ad_2.png)
