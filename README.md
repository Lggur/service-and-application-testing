# Автотесты сайта и Android-приложения

Учебный проект на Java для проверки поиска на сайте и работы со статьями в Android-приложении. Веб-тесты работают через Selenium WebDriver, мобильные — через Appium. Maven запускает оба набора через TestNG.

- **TV Tropes.** Поиск фильма и тропа, смена запроса, переход на вторую страницу выдачи и проверка пустой выдачи.
- **Wikipedia.** Поиск статьи *Necrorealism*, открытие *Soviet parallel cinema* и проверка заголовка, прокрутка до *Key figures*, пустая выдача и проверка языковых ссылок *Necrorealism*. У статьи есть французский перевод, а поиск испанского перевода показывает пустой список.

Сценарии и проверки лежат в `src/test/java/tests`. Действия на страницах, локаторы и ожидания вынесены в `src/test/java/pages`.

## Веб-тесты

Понадобятся JDK 17+, Maven 3.9+ и Google Chrome. Откройте терминал в папке с `pom.xml` и выполните:

```bash
mvn clean test
```

По умолчанию Chrome запускается с окном, поэтому нужен графический сеанс. В режиме без окна TV Tropes показывал проверку Cloudflare. Если сайт блокирует доступ, причина будет видна в отчёте. Selenium Manager подбирает ChromeDriver при первом запуске.

| Параметр | Значение по умолчанию |
| --- | --- |
| `-Dweb.url` | `https://tvtropes.org/` |
| `-Dweb.headless` | `false` |
| `-Dweb.chromeBinary` | Chrome определяется автоматически |
| `-Dwebdriver.chrome.driver` | ChromeDriver подбирает Selenium Manager |

## Мобильные тесты

Понадобятся JDK 17+, Maven 3.9+, Node.js 22, Android SDK с Platform Tools и телефон с USB-отладкой или запущенный Android-эмулятор.

1. Укажите папку SDK в `ANDROID_HOME` и добавьте её подкаталог `platform-tools` в `PATH`. На Windows путь `C:\Android\platform-tools\adb.exe` означает, что корень SDK — `C:\Android`. После изменения переменных перезапустите терминал, из которого будете запускать Appium.
2. Подключите разблокированный телефон по USB, разрешите отладку на телефоне и выполните `adb devices -l`. Для телефона или эмулятора в списке должен появиться статус `device`.
3. Установите [стабильный APK Wikipedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/). Если обычная Wikipedia уже установлена, используйте её. Откройте приложение и проверьте, что интерфейс и основной язык поиска — английские. Для сценариев нужен доступ к Wikipedia.

   ```bash
   adb install -r "/путь/к/wikipedia.apk"
   ```

4. Установите Appium и [UiAutomator2](https://github.com/appium/appium-uiautomator2-driver). Оставьте сервер работать в отдельном терминале.

   ```bash
   npm install -g appium@2.19.0
   appium driver install uiautomator2@4.2.9
   appium --address 127.0.0.1
   ```

5. В другом терминале откройте папку с `pom.xml` и запустите:

   ```bash
   mvn clean test -Pmobile
   ```

Если устройств несколько, передайте серийный номер из `adb devices -l` через `-Dandroid.udid`. Адрес Appium по умолчанию — `http://127.0.0.1:4723`. Его можно изменить через `-Dappium.url`.

```bash
mvn test -Pmobile -Dandroid.udid=emulator-5554
mvn test -Pall
```

Первая команда выбирает устройство, вторая запускает веб- и мобильные тесты вместе.

## Где проверялось

| Набор | Окружение и результат |
| --- | --- |
| TV Tropes | Chrome for Testing 159.0.8154.112 с окном. Прошли 5 из 5 проверок. |
| Wikipedia | Android 17, подключённый по USB. Прошли 5 из 5 проверок. |

## Где найти отчёт

После запуска откройте `target/surefire-reports/emailable-report.html`. Краткий итог есть в `TestSuite.txt`, а детали каждого теста — в `testng-results.xml`. Пример из веб-прогона:

```text
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
```
