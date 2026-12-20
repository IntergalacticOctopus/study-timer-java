Study Timer

Калькулятор продолжительности учебной сессии на Java 17.
Программа принимает количество занятий, длительность занятия и перерыва в минутах.
После последнего занятия перерыва нет.

Сборка и запуск

Нужны JDK 17 и Maven 3.9.

mvn -B -ntp clean verify
java -jar target/study-timer.jar 4 25 5


Ожидаемый вывод - "Total: 1 h 55 min". Для запуска готового JAR достаточно Java 17.

Запуск из GitHub Container Registry

docker pull ghcr.io/intergalacticoctopus/study-timer-java:v1.1.0
docker run --rm ghcr.io/intergalacticoctopus/study-timer-java:v1.1.0 4 25 5

Для четырёх занятий по 25 минут с тремя перерывами по 5 минут
программа выводит "Total: 1 h 55 min" и завершает работу.

Локальная сборка образа

Выполните из корня проекта при запущенном Docker.

docker build -t study-timer:local .
docker run --rm study-timer:local 4 25 5

На этапе builder Maven запускает тесты и собирает JAR с помощью JDK 17.
На этапе runtime в образ с JRE 17 копируется только study-timer.jar.

GitHub Actions

При push, pull request или ручном запуске задача build выполняет шесть тестов JUnit,
собирает JAR и сверяет вывод программы с ожидаемым. Зависимости Maven кэшируются
по pom.xml. Скачайте архив study-timer в разделе Artifacts на странице запуска
и распакуйте его. Срок хранения - 30 дней.

Чтобы опубликовать версию, отправьте новый тег из проверенного коммита.

git tag v1.1.0
git push origin v1.1.0

После успешной сборки тега с префиксом v задача deploy публикует JAR в GitHub Releases.
Параллельно задача docker присваивает образу имя и версию из Git-тега
при сборке, проверяет запуск и отправляет образ в GHCR
командой "docker push"". Для входа используется встроенный GITHUB_TOKEN.
Затем задача скачивает образ и проверяет результат запуска с аргументами 3 30 0.
Для следующего релиза используйте новый номер версии.
