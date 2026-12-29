package io.github.teggr.electrostatic.site;

import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Unmarshaller;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;

import java.nio.file.Files;
import java.nio.file.Path;

@Slf4j
public class SitePlugin {

    private static JAXBContext jaxbContext = null;

    static {
        try {
            jaxbContext = JAXBContext.newInstance(Site.class);
        } catch (JAXBException e) {
            throw new RuntimeException(e);
        }
    }

    @SneakyThrows
    public static Site loadFromFile(Path path) {

        Path siteConfigFile = path.resolve("site-config.xml");
        log.info("site config: " + siteConfigFile.toAbsolutePath());

        Unmarshaller unmarshaller = jaxbContext.createUnmarshaller();

        Site site = (Site) unmarshaller.unmarshal(Files.newInputStream(siteConfigFile));
        configureAnalytics(site);

        return site;
    }

    private static void configureAnalytics(Site site) {
        String scriptUrl = System.getenv("ANALYTICS_SCRIPT_URL");
        String siteId = System.getenv("ANALYTICS_SITE_ID");

        Analytics analytics = site.getAnalytics();
        if (scriptUrl != null && !scriptUrl.isBlank()) {
            if (analytics == null) {
                analytics = new Analytics();
            }
            analytics.setScriptUrl(scriptUrl.trim());
        }

        if (siteId != null && !siteId.isBlank()) {
            if (analytics == null) {
                analytics = new Analytics();
            }
            analytics.setSiteId(siteId.trim());
        }

        if (analytics != null) {
            if (analytics.getScriptUrl() == null || analytics.getScriptUrl().isBlank()) {
                analytics.setScriptUrl("https://analytics.rebelcraft.dev/tracker.js");
            }
            site.setAnalytics(analytics);
        }
    }
}
