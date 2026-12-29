package io.github.teggr.electrostatic.site;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class SitePluginTest {

    @TempDir
    Path inputDirectory;

    @Test
    void loadsAnalyticsFromXmlWithoutOptingInByDefault() throws Exception {
        Files.writeString(inputDirectory.resolve("site-config.xml"), """
            <site>
              <title>Test Site</title>
            </site>
            """);

        Site site = SitePlugin.loadFromFile(inputDirectory);

        assertNull(site.getAnalytics());
    }

    @Test
    void loadsConfiguredAnalyticsFromXml() throws Exception {
        Files.writeString(inputDirectory.resolve("site-config.xml"), """
            <site>
              <title>Test Site</title>
              <analytics>
                <scriptUrl>https://analytics.example.com/tracker.js</scriptUrl>
                <siteId>site-id</siteId>
              </analytics>
            </site>
            """);

        Site site = SitePlugin.loadFromFile(inputDirectory);

        assertEquals("https://analytics.example.com/tracker.js", site.getAnalytics().getScriptUrl());
        assertEquals("site-id", site.getAnalytics().getSiteId());
    }

    @Test
    void defaultsXmlAnalyticsScriptUrl() throws Exception {
        Files.writeString(inputDirectory.resolve("site-config.xml"), """
            <site>
              <title>Test Site</title>
              <analytics>
                <siteId>site-id</siteId>
              </analytics>
            </site>
            """);

        Site site = SitePlugin.loadFromFile(inputDirectory);

        assertEquals("https://analytics.rebelcraft.dev/tracker.js", site.getAnalytics().getScriptUrl());
    }
}
