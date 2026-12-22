Подготовка отдельного сервера

Виртуальная машина

Подойдёт отдельная ВМ Ubuntu Server 24.04 LTS x86_64 с публичным IPv4 или DNS.
Для учебного проекта ориентир — 1 vCPU, 2 ГБ RAM и 20 ГБ диска. Проверьте стоимость
у провайдера. В панели создайте ВМ, добавьте свой публичный SSH-ключ администратора.
Для GitHub-hosted runner нужен доступ к SSH на TCP 22. Адрес из домашней сети
без маршрута из GitHub не подойдёт. Порт 8080 наружу открывать не нужно.
Используйте вход по ключам. Убедитесь, что у вас есть доступ к консоли провайдера.

На чистой ВМ выполните команды через консоль провайдера или по SSH с правами sudo.
Выполните следующую команду отдельно, введите имя нового пользователя для деплоя
и нажмите Enter.

read -r DEPLOY_USER

Выполняйте команды в одной сессии, чтобы сохранить значение DEPLOY_USER.

sudo apt-get update
sudo apt-get install -y docker.io python3 python3-requests
sudo systemctl enable --now docker
sudo adduser --disabled-password --gecos "" "$DEPLOY_USER"
sudo usermod -aG docker "$DEPLOY_USER"
sudo install -d -m 700 -o "$DEPLOY_USER" -g "$DEPLOY_USER" "/home/$DEPLOY_USER/.ssh"
sudo -u "$DEPLOY_USER" docker info

Группа docker даёт полномочия уровня root. Используйте отдельную учебную ВМ
и отдельный ключ. При повторной подготовке пропустите создание существующей учётной записи.
Если Docker Engine уже установлен, оставьте его и установите только пакеты Python.

Отдельный ключ для GitHub Actions

На своём ПК в PowerShell выполните команду. Задайте пустую парольную фразу
двумя нажатиями Enter для автоматического входа. Не перезаписывайте имеющийся ключ.

ssh-keygen -t ed25519 -f "$HOME/.ssh/study_timer_ci" -C "study-timer-ci"
Get-Content "$HOME/.ssh/study_timer_ci.pub"

На сервере выполните следующие команды. Вставьте полную строку из .pub
в ответ на read. Приватный ключ на сервер не копируйте.

read -r public_key

printf 'restrict %s\n' "$public_key" | sudo tee -a "/home/$DEPLOY_USER/.ssh/authorized_keys" >/dev/null
sudo chown "$DEPLOY_USER:$DEPLOY_USER" "/home/$DEPLOY_USER/.ssh/authorized_keys"
sudo chmod 600 "/home/$DEPLOY_USER/.ssh/authorized_keys"

В консоли провайдера выполните команду для проверки подлинности сервера.

awk '{print "timer-host", $1, $2}' /etc/ssh/ssh_host_ed25519_key.pub

Сохраните её целиком. Псевдоним timer-host совпадает с HostKeyAlias в ci/deploy.sh.

Секреты и доступ к деплою

В репозитории откройте Settings → Environments → New environment → production.
В Deployment branches and tags выберите Selected branches and tags и разрешите
только теги v*. Ограничьте создание релизных тегов доверенными участниками.
В Environment secrets добавьте четыре значения.

DEPLOY_HOST - публичный IP или DNS-имя сервера без схемы и порта.
DEPLOY_USER - имя пользователя, созданного на сервере для деплоя.
DEPLOY_KEY - приватный ключ study_timer_ci целиком с первой и последней строкой.
DEPLOY_KNOWN_HOSTS - строка timer-host из консоли сервера.

Приватный ключ можно скопировать в буфер обмена командой PowerShell.

Get-Content -Raw "$HOME/.ssh/study_timer_ci" | Set-Clipboard

После вставки очистите буфер и историю буфера обмена.
Не отправляйте ключи в чат, отчёт или репозиторий. Убедитесь, что у репозитория
есть право публикации в уже созданный пакет GHCR. Отдельный PAT не нужен.

Проверка

Отправьте тег по инструкции в основном README. В Actions откройте задачу deploy.
В первом запуске на чистой ВМ ожидается changed=1. При втором запуске должны быть
changed=0, failed=0 и unreachable=0. Для проверки контейнера выполните команды на сервере.

sudo docker ps --filter name=study-timer
curl -fsS 'http://127.0.0.1:8080/plan?sessions=4&focus=25&pause=5'

Для проверки из браузера подставьте своё имя администратора и адрес ВМ в PowerShell.
Используйте административный ключ, поскольку у ключа CI отключено перенаправление портов.

ssh -N -L 18080:127.0.0.1:8080 ADMIN@HOST

Пока туннель открыт, откройте в браузере следующий адрес.

http://127.0.0.1:18080/plan?sessions=4&focus=25&pause=5

Ожидаемый ответ - {"totalMinutes":115}. Закройте туннель сочетанием Ctrl+C.
Не удаляйте ВМ до проверки работы ментором. Затем отключите платные ресурсы,
удалите ключ CI из authorized_keys и секреты учебного окружения.

Документация

https://docs.docker.com/engine/install/linux-postinstall/
https://ubuntu.com/server/docs/openssh-server/
https://docs.github.com/en/actions/how-tos/deploy/configure-and-manage-deployments/manage-environments
