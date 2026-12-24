package pages.web;

import java.net.URI;
import java.time.Duration;
import org.openqa.selenium.By;
import org.openqa.selenium.Keys;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

public class TvTropesPage {
    private static final By SEARCH_FIELD = By.cssSelector(".gsc-input input");
    private static final String RESULT_LINK = ".gsc-webResult div.gs-title > a.gs-title";
    private static final By CURRENT_PAGE = By.cssSelector(".gsc-cursor-current-page");

    private final WebDriver browser;
    private final WebDriverWait wait;
    private final URI siteUrl;

    public TvTropesPage(WebDriver browser, String url) {
        this.browser = browser;
        siteUrl = URI.create(url);
        wait = new WebDriverWait(browser, Duration.ofSeconds(25));
    }

    public void openHomePage() {
        open("/");
    }

    public void openSearch() {
        open("/pmwiki/search_result.php");
    }

    public void submitQuery(String query) {
        var field = wait.until(ExpectedConditions.elementToBeClickable(SEARCH_FIELD));
        field.clear();
        field.sendKeys(query, Keys.ENTER);
    }

    public String currentQuery() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(SEARCH_FIELD))
                .getDomProperty("value");
    }

    public String noResultsMessage() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(
                By.cssSelector(".gs-no-results-result .gs-snippet"))).getText();
    }

    public String resultTitle(String path) {
        By link = By.cssSelector(RESULT_LINK + "[href$='" + path + "']");
        return wait.until(ExpectedConditions.visibilityOfElementLocated(link)).getText();
    }

    public String firstResultUrl() {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector(RESULT_LINK)))
                .getDomProperty("href");
    }

    public void goToResultsPage(String pageNumber) {
        By button = By.xpath("//*[contains(@class,'gsc-cursor-page') and normalize-space(.)='" + pageNumber + "']");
        wait.until(ExpectedConditions.elementToBeClickable(button)).click();
        wait.until(ExpectedConditions.textToBe(CURRENT_PAGE, pageNumber));
    }

    public String waitForDifferentFirstResult(String previousUrl) {
        return wait.until(driver -> driver.findElements(By.cssSelector(RESULT_LINK)).stream()
                .filter(WebElement::isDisplayed)
                .findFirst()
                .map(element -> element.getDomProperty("href"))
                .filter(url -> !url.equals(previousUrl))
                .orElse(null));
    }

    private void open(String path) {
        browser.get(siteUrl.resolve(path).toString());
        checkAvailability();
    }

    private void checkAvailability() {
        if (browser.getTitle().contains("Just a moment") || !browser.findElements(By.id("challenge-form")).isEmpty()) {
            throw new IllegalStateException("TV Tropes показывает проверку Cloudflare. Страница сайта недоступна.");
        }
    }
}
