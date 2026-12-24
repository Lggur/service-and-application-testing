# Автотесты сайта и Android-приложения

Проект по [заданию](Task.txt). Веб-тесты используют Selenium WebDriver, мобильные тесты используют Appium Java Client. Оба набора запускаются через Maven и TestNG.

## Что проверяется

| Цель | Сценарии |
| --- | --- |
| TV Tropes | Поиск фильма и тропа, проверка пустой выдачи, обновление результатов при новом запросе, переход на вторую страницу выдачи |
| Wikipedia для Android | Поиск Necrorealism, открытие Soviet parallel cinema с проверкой заголовка, прокрутка до Key figures, пустая выдача, проверка французского и испанского переводов статьи о некрореализме |

Классы в `src/test/java/pages` содержат локаторы, действия и явные ожидания. В `src/test/java/tests` описаны сценарии и проверки. Поисковые запросы сайта параметризованы через TestNG DataProvider.

## Веб-тесты

Требуются JDK 17 или новее, Maven 3.9+, Google Chrome с графическим сеансом и доступ к сайту. Selenium Manager подбирает ChromeDriver при первом запуске.

```bash
mvn clean test
```

| Параметр | Значение по умолчанию |
| --- | --- |
| `web.url` | `https://tvtropes.org/` |
| `web.headless` | `false` |
| `web.chromeBinary` | Путь определяется Selenium |
| `webdriver.chrome.driver` | Драйвер подбирает Selenium Manager |

## Android-тесты

1. Установите Android SDK и Platform Tools. Задайте `ANDROID_HOME` и добавьте `$ANDROID_HOME/platform-tools` в `PATH`. Запустите эмулятор или подключите тестовое устройство с включённой отладкой по USB. Проверьте статус `device` командой `adb devices -l`.
2. Скачайте [стабильный APK Wikipedia](https://releases.wikimedia.org/mobile/android/wikipedia/stable/) и установите его. Сценарии рассчитаны на английский интерфейс и английский язык поиска. Устройство должно иметь доступ к Wikipedia.

   ```bash
   adb install -r /путь/к/wikipedia.apk
   ```

3. Установите Appium через npm и добавьте [драйвер UiAutomator2](https://github.com/appium/appium-uiautomator2-driver). Для Appium 2.19.0 и драйвера 4.2.9 подойдёт Node.js 22. Запустите сервер в отдельном терминале.

   ```bash
   npm install -g appium@2.19.0
   appium driver install uiautomator2@4.2.9
   appium --address 127.0.0.1
   ```

4. Запустите набор. При нескольких подключённых устройствах передайте идентификатор из `adb devices -l`.

   ```bash
   mvn test -Pmobile
   mvn test -Pmobile -Dandroid.udid=emulator-5554
   mvn test -Pmobile "-Dtest=WikipediaSearchTest#searchShowsArticleByTitle"
   ```

Адрес сервера можно изменить параметром `-Dappium.url=http://127.0.0.1:4723`. Тесты запускают установленный пакет `org.wikipedia`, пропускают экран знакомства при его появлении и сохраняют данные приложения между прогонами. Оба набора можно запустить одной командой `mvn test -Pall`.

## Отчёты и проверенное окружение

Surefire сохраняет текстовые и XML-отчёты в `target/surefire-reports/`. Сводка запуска находится в `TestSuite.txt`, результаты отдельных сценариев — в `testng-results.xml`, а HTML-отчёт TestNG доступен в `emailable-report.html`. Сохраняйте отчёты перед запуском другого набора в том же каталоге.

Для TV Tropes по умолчанию используется Chrome с окном. В режиме без окна сайт показывал проверку Cloudflare. Если главная страница закрыта проверкой, TestNG фиксирует одну ошибку подготовки и отмечает сценарии как пропущенные. Страницы статей также могут закрываться уведомлением о рекламе или подписке. Веб-набор проверяет публичную выдачу.

Проверено на Linux, JDK 21, Maven 3.9.12 и Chrome for Testing 159.0.8154.112 с окном. Итог Surefire:

```text
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
```

Четыре исходных мобильных сценария прошли на Samsung SM-S721B с Android 17 по USB. Сценарий с прокруткой скомпилирован и ожидает прогона на устройстве. Для повторного прогона подойдёт Android-телефон с USB-отладкой или ПК с доступным ускорением Android-эмулятора.

Во время проверки переводов приложение фильтрует языковые ссылки самой статьи. На момент подготовки сценария французская статья доступна, а в испанской версии отсутствует связанная статья. Эти данные могут измениться при редактировании Wikipedia.
