package io.github.teggr.electrostatic.theme.includes;

import io.github.teggr.electrostatic.site.Analytics;
import io.github.teggr.electrostatic.site.PostHog;
import io.github.teggr.electrostatic.site.Site;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AnalyticsTagCreatorTest {

    @Test
    void rendersNothingByDefault() {
        assertNull(AnalyticsTagCreator.create(new Site()));
    }

    @Test
    void rendersSelfHostedTrackerSnippet() {
        Site site = new Site();
        site.setAnalytics(new Analytics("https://analytics.example.com/", "pk_123"));

        assertEquals(
                "<script src=\"https://analytics.example.com/tracker.js\" async data-site=\"pk_123\"></script>",
                AnalyticsTagCreator.create(site).render());
    }

    @Test
    void incompleteConfigurationRendersNothing() {
        Site site = new Site();
        site.setAnalytics(new Analytics("https://analytics.example.com", " "));

        assertNull(AnalyticsTagCreator.create(site));
    }

    @Test
    void selfHostedTrackerReplacesPostHogSoOnlyOneTagIsRendered() {
        Site site = new Site();
        site.setPosthog(new PostHog("phc_test", "https://eu.i.posthog.com"));
        site.setAnalytics(new Analytics("https://analytics.example.com", "pk_123"));

        String html = AnalyticsTagCreator.create(site).render();

        assertTrue(html.contains("tracker.js"));
        assertFalse(html.contains("posthog"));
    }

    @Test
    void postHogOutputUnchangedWhenSelfHostedNotConfigured() {
        Site site = new Site();
        site.setPosthog(new PostHog("phc_test", "https://eu.i.posthog.com"));

        assertEquals(PostHogTagCreator.create(site).render(), AnalyticsTagCreator.create(site).render());
    }

    @Test
    void rejectsInvalidTrackerUrls() {
        for (String url : new String[] {"http://analytics.example.com", "https://analytics.example.com/path",
                "https://analytics.example.com?x=1", "analytics.example.com"}) {
            Site site = new Site();
            site.setAnalytics(new Analytics(url, "pk"));
            assertThrows(IllegalArgumentException.class, () -> AnalyticsTagCreator.create(site), url);
        }
    }

    @Test
    void allowsHttpForLocalhost() {
        Site site = new Site();
        site.setAnalytics(new Analytics("http://localhost:8080", "pk"));

        assertTrue(AnalyticsTagCreator.create(site).render().contains("src=\"http://localhost:8080/tracker.js\""));
    }
}
