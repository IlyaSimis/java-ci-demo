# Number Summary API

Небольшое собственное Java 17-приложение без внешних runtime-зависимостей. Оно принимает список чисел и возвращает количество, сумму, минимум, максимум и среднее значение. Есть HTML-интерфейс, healthcheck, unit-тесты и API E2E-сценарий.

## Локальный запуск

```bash
mvn clean verify
java -jar target/number-summary-api.jar
```

Откройте `http://localhost:8080` или выполните:

```bash
curl 'http://localhost:8080/api/summary?values=2,4,8,16'
# {"count":4,"sum":30.0,"min":2.0,"max":16.0,"average":7.5}
bash scripts/e2e.sh
```

## CI/CD

Workflow `.github/workflows/ci-cd.yml` запускается для push и pull request в `main`, а также вручную.

- **build**: Java 17, кэш Maven, unit-тесты, исполняемый JAR и отчёты как artifacts.
- **security**: CodeQL (SAST), Trivy по зависимостям (SCA), Gitleaks (поиск секретов).
- **docker**: multistage build, запуск кандидата, E2E через API, публикация в GHCR с тегами `latest` и `sha-<commit>`, повторный E2E скачанного опубликованного образа.
- **deploy**: включается переменной репозитория `DEPLOY_ENABLED=true`; разворачивает уже опубликованный тег через идемпотентный Ansible Playbook и проверяет API на удалённом Linux-сервере. Требуются переменные `DEPLOY_HOST`, `DEPLOY_USER`, `DEPLOY_SSH_PORT` и секрет `DEPLOY_SSH_PRIVATE_KEY`. Docker Engine должен быть установлен на сервере.

Ошибка любого обязательного этапа останавливает последующие jobs благодаря `needs`. Публикация и деплой не выполняются для pull request.

## Docker

```bash
docker build -t number-summary-api:local .
docker run --rm -p 8080:8080 number-summary-api:local
```

Скачивание и запуск опубликованного образа:

```bash
docker pull ghcr.io/ilyasimis/java-ci-demo:latest
docker run --rm -p 8080:8080 ghcr.io/ilyasimis/java-ci-demo:latest
curl 'http://localhost:8080/api/summary?values=2,4,8,16'
```

Конкретная воспроизводимая версия: `ghcr.io/ilyasimis/java-ci-demo:sha-<полный SHA commit>`.

## Ansible

Шаблон без секретов: `ansible/inventory.example.yml`. После заполнения собственной копии:

```bash
ansible-galaxy collection install community.docker
ansible-playbook -i inventory.yml -e image_tag=latest ansible/playbook.yml
ansible-playbook -i inventory.yml -e image_tag=latest ansible/playbook.yml
```

Повторный запуск не должен сообщать `changed` для контейнера и проверок, если конфигурация и образ не изменились. Публичный GHCR-пакет не требует передачи registry credentials на сервер.
