package io.github.teggr.electrostatic.theme.includes;

import io.github.teggr.electrostatic.site.Analytics;
import io.github.teggr.electrostatic.site.Site;
import j2html.tags.DomContent;

import static j2html.TagCreator.script;

public class AnalyticsTagCreator {

    private static final String DEFAULT_SCRIPT_URL = "https://analytics.rebelcraft.dev/tracker.js";

    public static DomContent create(Site site) {
        Analytics analytics = site.getAnalytics();
        if (analytics == null || analytics.getSiteId() == null || analytics.getSiteId().isBlank()) {
            return null;
        }

        String scriptUrl = analytics.getScriptUrl();
        if (scriptUrl == null || scriptUrl.isBlank()) {
            scriptUrl = DEFAULT_SCRIPT_URL;
        } else {
            scriptUrl = scriptUrl.trim();
        }

        if (!scriptUrl.startsWith("https://")) {
            throw new IllegalArgumentException("Analytics script URL must use HTTPS");
        }

        return script()
                .withSrc(scriptUrl)
                .attr("async")
                .attr("data-site", analytics.getSiteId().trim());
    }
}
