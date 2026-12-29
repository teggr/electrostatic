package io.github.teggr.electrostatic.theme.includes;

import io.github.teggr.electrostatic.site.Analytics;
import io.github.teggr.electrostatic.site.Site;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnalyticsTagCreatorTest {

    @Test
    void doesNotRenderWhenSiteIdIsMissing() {
        assertNull(AnalyticsTagCreator.create(new Site()));
        assertNull(AnalyticsTagCreator.create(siteWithAnalytics(new Analytics(null, " "))));
    }

    @Test
    void rendersDefaultTrackerScriptWithSiteId() {
        Site site = siteWithAnalytics(new Analytics(null, "90fff2f2b4314ed08bb71b96caf4adff"));

        String html = AnalyticsTagCreator.create(site).render();

        assertTrue(html.contains("async"));
        assertTrue(html.contains("src=\"https://analytics.rebelcraft.dev/tracker.js\""));
        assertTrue(html.contains("data-site=\"90fff2f2b4314ed08bb71b96caf4adff\""));
    }

    @Test
    void rendersOverriddenTrackerScript() {
        Site site = siteWithAnalytics(new Analytics("https://analytics.example.com/tracker.js", "site-id"));

        String html = AnalyticsTagCreator.create(site).render();

        assertTrue(html.contains("src=\"https://analytics.example.com/tracker.js\""));
        assertTrue(html.contains("data-site=\"site-id\""));
    }

    @Test
    void rejectsNonHttpsScriptUrl() {
        Site site = siteWithAnalytics(new Analytics("http://analytics.example.com/tracker.js", "site-id"));

        assertThrows(IllegalArgumentException.class, () -> AnalyticsTagCreator.create(site));
    }

    private static Site siteWithAnalytics(Analytics analytics) {
        Site site = new Site();
        site.setAnalytics(analytics);
        return site;
    }
}
