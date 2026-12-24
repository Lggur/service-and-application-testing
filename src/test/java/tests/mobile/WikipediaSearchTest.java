package tests.mobile;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import java.io.IOException;
import java.net.MalformedURLException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import org.openqa.selenium.TimeoutException;
import org.testng.ITestResult;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;
import pages.mobile.WikipediaPage;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertTrue;

@Test(groups = "android")
public class WikipediaSearchTest {
    private static final String NECROREALISM = "Necrorealism";

    private AndroidDriver driver;
    private WikipediaPage wikipedia;

    @BeforeMethod(alwaysRun = true)
    public void launchApp() throws MalformedURLException {
        var options = new UiAutomator2Options()
                .setDeviceName("Android")
                .setAppPackage("org.wikipedia")
                .setAppActivity("org.wikipedia.main.MainActivity")
                .setAppWaitActivity("org.wikipedia.*")
                .setNoReset(true);
        options.setCapability("appium:forceAppLaunch", true);
        options.setCapability("appium:shouldTerminateApp", true);
        String deviceId = System.getProperty("android.udid");
        if (deviceId != null) {
            options.setUdid(deviceId);
        }
        var serverUrl = URI.create(System.getProperty("appium.url", "http://127.0.0.1:4723")).toURL();
        driver = new AndroidDriver(serverUrl, options);
        try {
            wikipedia = new WikipediaPage(driver);
        } catch (TimeoutException failure) {
            saveUiDump("startup", failure);
            throw failure;
        }
    }

    private void saveUiDump(String step, Throwable failure) {
        try {
            Path directory = Path.of("target", "mobile-diagnostics");
            Files.createDirectories(directory);
            Path file = Files.createTempFile(directory, "wikipedia-ui-" + step + "-", ".xml");
            Files.writeString(file, driver.getPageSource());
            System.err.printf("Экран при сбое: %s (%s/%s)%n",
                    file.toAbsolutePath(), driver.getCurrentPackage(), driver.currentActivity());
        } catch (IOException | RuntimeException diagnosticFailure) {
            failure.addSuppressed(diagnosticFailure);
        }
    }

    @AfterMethod(alwaysRun = true)
    public void closeApp(ITestResult result) {
        if (driver == null) {
            return;
        }
        try {
            if (result.getStatus() == ITestResult.FAILURE && result.getThrowable() != null) {
                saveUiDump(result.getMethod().getMethodName(), result.getThrowable());
            }
            driver.quit();
        } finally {
            driver = null;
        }
    }

    @Test
    public void searchShowsArticleByTitle() {
        wikipedia.search("Necroreal");
        assertEquals(wikipedia.resultTitle(NECROREALISM), NECROREALISM);
    }

    @Test
    public void openingResultShowsExpectedArticleHeading() {
        wikipedia.search("Soviet parallel cinema");
        wikipedia.openResult("Soviet parallel cinema");
        assertEquals(wikipedia.articleHeading("Soviet parallel cinema"), "Soviet parallel cinema");
    }

    @Test
    public void scrollingArticleRevealsKeyFigures() {
        String article = "Soviet parallel cinema";
        wikipedia.search(article);
        wikipedia.openResult(article);
        assertEquals(wikipedia.articleHeading(article), article);
        assertTrue(wikipedia.scrollToArticleHeading("Key figures"),
                "Заголовок «Key figures» не появился в видимой области статьи после прокрутки");
    }

    @Test
    public void unknownQueryShowsNoResults() {
        wikipedia.search("qzxvjqmkwpbfxz");
        String message = wikipedia.noResultsMessage();
        assertTrue(message.equals("No results") || message.equals("No results found"),
                "Неожиданное сообщение при пустой выдаче: " + message);
    }

    @Test
    public void necrorealismHasFrenchButNoSpanishTranslation() {
        wikipedia.search(NECROREALISM);
        wikipedia.openResult(NECROREALISM);
        assertEquals(wikipedia.articleHeading(NECROREALISM), NECROREALISM);
        wikipedia.openArticleLanguages();

        wikipedia.filterArticleLanguages("Spanish");
        assertEquals(wikipedia.noTranslationMessage(), "No languages found");

        wikipedia.filterArticleLanguages("French");
        wikipedia.openTranslation("Nécroréalisme");
        assertEquals(wikipedia.articleHeading("Nécroréalisme"), "Nécroréalisme");
    }
}
