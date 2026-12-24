package tests.web;

import org.openqa.selenium.chrome.ChromeDriver;
import org.openqa.selenium.chrome.ChromeOptions;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.BeforeClass;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import pages.web.TvTropesPage;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotEquals;
import static org.testng.Assert.assertTrue;

@Test(groups = "web")
public class TvTropesSearchTest {
    private static final String FILM = "/pmwiki/pmwiki.php/Film/GroundhogDay";
    private static final String TROPE = "/pmwiki/pmwiki.php/Main/GroundhogDayLoop";

    private ChromeDriver browser;
    private TvTropesPage site;

    @BeforeClass(alwaysRun = true)
    public void checkSiteAvailability() {
        var preflightBrowser = createBrowser();
        try {
            new TvTropesPage(preflightBrowser, siteUrl()).openHomePage();
        } finally {
            preflightBrowser.quit();
        }
    }

    @BeforeMethod(alwaysRun = true)
    public void openBrowser() {
        browser = createBrowser();
        site = new TvTropesPage(browser, siteUrl());
    }

    private ChromeDriver createBrowser() {
        var options = new ChromeOptions();
        options.addArguments("--window-size=1440,1000");
        if (Boolean.parseBoolean(System.getProperty("web.headless", "false"))) {
            options.addArguments("--headless=new");
        }
        String path = System.getProperty("web.chromeBinary");
        if (path != null) {
            options.setBinary(path);
        }
        return new ChromeDriver(options);
    }

    private String siteUrl() {
        return System.getProperty("web.url", "https://tvtropes.org/");
    }

    @AfterMethod(alwaysRun = true)
    public void closeBrowser() {
        if (browser != null) {
            browser.quit();
        }
    }

    @DataProvider
    public Object[][] searchQueries() {
        return new Object[][] {
                {"Groundhog Day Loop", TROPE, "Groundhog Day Loop"},
                {"Groundhog Day film", FILM, "Groundhog Day"}
        };
    }

    @Test(dataProvider = "searchQueries")
    public void searchFindsExpectedArticle(String query, String path, String title) {
        site.openSearch();
        site.submitQuery(query);
        assertTrue(site.resultTitle(path).replace("\"", "").contains(title));
    }

    @Test
    public void unknownQueryShowsNoResults() {
        site.openSearch();
        site.submitQuery("qzxvjqmkwpbfxz");
        assertEquals(site.noResultsMessage(), "Your search did not match any results.");
    }

    @Test
    public void newQueryUpdatesResults() {
        site.openSearch();
        site.submitQuery("Groundhog Day film");
        assertTrue(site.resultTitle(FILM).contains("Groundhog Day"));
        site.submitQuery("Chain Link Fence");
        assertTrue(site.resultTitle("/pmwiki/pmwiki.php/Main/ChainLinkFence").contains("Fence"));
        assertEquals(site.currentQuery(), "Chain Link Fence");
    }

    @Test
    public void secondPageShowsDifferentResults() {
        site.openSearch();
        site.submitQuery("Groundhog Day Loop");
        String firstUrl = site.firstResultUrl();
        site.goToResultsPage("2");
        assertNotEquals(site.waitForDifferentFirstResult(firstUrl), firstUrl);
    }
}
