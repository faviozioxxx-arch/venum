# VENOM DLC — сборка через GitHub

Проект: Fabric client mod для Minecraft **1.21.11**, Java **21**.

## Быстрый способ получить JAR через GitHub Actions

### 1. Распакуйте архив
Распакуйте `VENOM-DLC-project.zip` на компьютере. Внутри должна быть папка `VENOM-DLC`, а в ней `build.gradle`, `settings.gradle`, `gradle.properties` и папка `src`.

### 2. Создайте репозиторий GitHub
1. Откройте https://github.com и войдите в аккаунт.
2. Нажмите **+** в правом верхнем углу → **New repository**.
3. Название: `VENOM-DLC`.
4. Выберите **Public** или **Private**.
5. Нажмите **Create repository**.

### 3. Загрузите исходники
1. Откройте созданный репозиторий.
2. Нажмите **Add file** → **Upload files**.
3. Откройте папку `VENOM-DLC` на компьютере и выделите ВСЁ её содержимое: `build.gradle`, `settings.gradle`, `gradle.properties`, `src`, `server`, `.github`, `.gitignore`, `README_RU.md`, `LICENSE`.
4. Перетащите содержимое в окно GitHub. Важно: файлы `build.gradle` и `settings.gradle` должны лежать в корне репозитория, а не внутри дополнительной папки `VENOM-DLC`.
5. Внизу нажмите **Commit changes**.

### 4. Запустите сборку
1. В репозитории откройте вкладку **Actions**.
2. Выберите workflow **Build VENOM DLC** слева.
3. Нажмите **Run workflow** → ещё раз **Run workflow**.
4. Дождитесь окончания. Зелёная галочка означает, что сборка прошла; красный крестик — что произошла ошибка.
5. Откройте завершённый запуск workflow. Внизу страницы найдите **Artifacts**.
6. Скачайте `VENOM-DLC-fabric-1.21.11` и распакуйте ZIP. Внутри будет JAR из `build/libs`.

Если вкладка Actions предлагает включить workflows, разрешите их для репозитория и повторите шаг 3–4.

### 5. Установите мод
1. Установите Minecraft Java Edition **1.21.11**.
2. Установите **Fabric Loader** для версии 1.21.11.
3. Запустите Fabric-профиль один раз и закройте игру.
4. Скачайте Fabric API для Minecraft 1.21.11.
5. Положите JAR мода и JAR Fabric API в `%AppData%\\.minecraft\\mods`.
6. Запустите Minecraft через профиль Fabric.
7. В игре нажмите **Right Shift**, чтобы открыть меню VENOM DLC.

Требуется Java 21. Не кладите ZIP с артефактом целиком в `mods` — нужен именно `.jar`.

## Сборка локально (Windows)
Нужен JDK 21 и Gradle 9.2.1. Откройте PowerShell в корне проекта и выполните:

```powershell
gradle --version
gradle clean build
```

Готовые JAR-файлы появятся в `build\\libs\\`.

## Важно о составе проекта
- В исходниках есть HUD (watermark, координаты, FPS, часы), переключатель прицела, меню и экран проверки лицензии.
- `Totem notifications` — пока заглушка интерфейса, а не готовая функция.
- Проверка ключа требует настроенного PHP API. Без `verify_endpoint` экран активации не сможет проверить ключ.
- Проект нацелен на Minecraft 1.21.11; не устанавливайте его на 1.21.4 или другие версии.
- GitHub Actions workflow добавлен для автоматической сборки и публикации JAR как Artifact.
