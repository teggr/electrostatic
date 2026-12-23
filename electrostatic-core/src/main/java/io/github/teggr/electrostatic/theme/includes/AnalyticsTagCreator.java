package io.github.teggr.electrostatic.theme.includes;

import io.github.teggr.electrostatic.site.Analytics;
import io.github.teggr.electrostatic.site.Site;
import j2html.tags.DomContent;

import java.net.URI;

import static j2html.TagCreator.script;

/**
 * Renders the single analytics tag for a page. A configured self-hosted tracker takes
 * precedence over PostHog; with neither configured nothing is rendered.
 */
public class AnalyticsTagCreator {

    public static DomContent create(Site site) {
        DomContent selfHosted = createSelfHosted(site.getAnalytics());
        if (selfHosted != null) {
            return selfHosted;
        }
        return PostHogTagCreator.create(site);
    }

    private static DomContent createSelfHosted(Analytics analytics) {
        if (analytics == null
                || isBlank(analytics.getTrackerUrl())
                || isBlank(analytics.getSiteKey())) {
            return null;
        }
        String origin = normaliseOrigin(analytics.getTrackerUrl().trim());
        return script()
                .withSrc(origin + "/tracker.js")
                .attr("async")
                .attr("data-site", analytics.getSiteKey().trim());
    }

    static String normaliseOrigin(String value) {
        URI uri;
        try {
            uri = URI.create(value);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Analytics tracker URL is not a valid URL", e);
        }
        String scheme = uri.getScheme() == null ? "" : uri.getScheme().toLowerCase();
        String host = uri.getHost();
        boolean bare = host != null
                && uri.getRawUserInfo() == null
                && uri.getRawQuery() == null
                && uri.getRawFragment() == null
                && (uri.getRawPath() == null || uri.getRawPath().matches("/*"));
        boolean local = "localhost".equals(host) || "127.0.0.1".equals(host);
        if (!bare || !(scheme.equals("https") || (scheme.equals("http") && local))) {
            throw new IllegalArgumentException(
                    "Analytics tracker URL must be an https origin without a path (http is allowed for localhost only)");
        }
        return scheme + "://" + uri.getRawAuthority();
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
