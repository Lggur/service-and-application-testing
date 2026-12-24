package pages.mobile;

import io.appium.java_client.AppiumBy;
import io.appium.java_client.android.AndroidDriver;
import java.time.Duration;
import java.util.Map;
import org.openqa.selenium.By;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.remote.RemoteWebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class WikipediaPage {
    private static final By HOME_SEARCH = By.xpath("//*[@resource-id='org.wikipedia:id/search_text_view']"
            + " | //*[@resource-id='org.wikipedia:id/main_nav_bar']//*[@text='Search']");
    private static final By SKIP_ONBOARDING = resourceId("fragment_onboarding_skip_button");
    private static final By SEARCH_CARD = resourceId("search_card");
    private static final By SEARCH_FIELD = resourceId("search_src_text");
    private static final By EMPTY_RESULTS = By.xpath("//*[@resource-id='org.wikipedia:id/fragment_search_results']"
            + "//*[@text='No results' or @text='No results found'] | //*[@resource-id='org.wikipedia:id/search_empty_text']");

    private static final String ARTICLE_WEB_VIEW_XPATH =
            "//*[@resource-id='org.wikipedia:id/page_web_view' or @class='android.webkit.WebView']";
    private static final By ARTICLE_WEB_VIEW = By.xpath(ARTICLE_WEB_VIEW_XPATH);
    private static final int MAX_ARTICLE_SCROLLS = 20;

    private final AndroidDriver driver;
    private final WebDriverWait wait;

    public WikipediaPage(AndroidDriver driver) {
        this.driver = driver;
        wait = new WebDriverWait(driver, Duration.ofSeconds(45));
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(SKIP_ONBOARDING),
                ExpectedConditions.visibilityOfElementLocated(HOME_SEARCH)));
        if (driver.findElements(SKIP_ONBOARDING).stream().anyMatch(WebElement::isDisplayed)) {
            click(SKIP_ONBOARDING);
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(HOME_SEARCH));
    }

    public void search(String query) {
        click(HOME_SEARCH);
        wait.until(ExpectedConditions.or(
                ExpectedConditions.visibilityOfElementLocated(SEARCH_FIELD),
                ExpectedConditions.elementToBeClickable(SEARCH_CARD)));
        if (driver.findElements(SEARCH_FIELD).stream().noneMatch(WebElement::isDisplayed)) {
            click(SEARCH_CARD);
        }
        wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_FIELD)).sendKeys(query);
    }

    public String resultTitle(String title) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(result(title))).getText();
    }

    public void openResult(String title) {
        click(By.xpath(resultXPath(title) + "/ancestor-or-self::*[@clickable='true'][1]"));
    }

    public String articleHeading(String title) {
        // Заголовок читается из дерева доступности WebView, где отображается сама статья.
        return wait.until(ExpectedConditions.visibilityOfElementLocated(articleText(title))).getText();
    }

    public boolean scrollToArticleHeading(String title) {
        var article = (RemoteWebElement) wait.until(ExpectedConditions.visibilityOfElementLocated(ARTICLE_WEB_VIEW));
        By heading = articleText(title);

        // Прокручиваем только область статьи небольшими шагами, чтобы не перескочить заголовок.
        for (int scrollCount = 0; scrollCount < MAX_ARTICLE_SCROLLS; scrollCount++) {
            if (isHeadingInView(heading, article)) {
                return true;
            }
            Object canScrollMore = driver.executeScript("mobile: scrollGesture", Map.of(
                    "elementId", article.getId(),
                    "direction", "down",
                    "percent", 0.65));
            if (Boolean.FALSE.equals(canScrollMore)) {
                break;
            }
        }
        return isHeadingInView(heading, article);
    }

    private boolean isHeadingInView(By heading, WebElement article) {
        var viewport = article.getRect();
        for (WebElement element : driver.findElements(heading)) {
            if (element.isDisplayed()) {
                var bounds = element.getRect();
                if (bounds.getHeight() > 0 && bounds.getY() >= viewport.getY()
                        && bounds.getY() + bounds.getHeight() <= viewport.getY() + viewport.getHeight()) {
                    return true;
                }
            }
        }
        return false;
    }

    private static By articleText(String text) {
        return By.xpath(ARTICLE_WEB_VIEW_XPATH + "//*[@text='" + text + "']");
    }

    public String noResultsMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(EMPTY_RESULTS)).getText();
    }

    public void openArticleLanguages() {
        click(resourceId("page_language"));
        wait.until(ExpectedConditions.visibilityOfElementLocated(byText("Other languages")));
        click(AppiumBy.accessibilityId("Search"));
    }

    public void filterArticleLanguages(String language) {
        var field = wait.until(ExpectedConditions.elementToBeClickable(By.className("android.widget.EditText")));
        field.clear();
        field.sendKeys(language);
    }

    public String noTranslationMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(byText("No languages found"))).getText();
    }

    public void openTranslation(String title) {
        click(byText(title));
    }

    private static By byText(String label) {
        return By.xpath("//*[@text='" + label + "']");
    }

    private void click(By locator) {
        wait.until(ExpectedConditions.elementToBeClickable(locator)).click();
    }

    private static By result(String title) {
        return By.xpath(resultXPath(title));
    }

    private static String resultXPath(String title) {
        return "//*[@resource-id='org.wikipedia:id/fragment_search_results']"
                + "//*[@text='" + title + "']";
    }

    private static By resourceId(String name) {
        return By.id("org.wikipedia:id/" + name);
    }
}
