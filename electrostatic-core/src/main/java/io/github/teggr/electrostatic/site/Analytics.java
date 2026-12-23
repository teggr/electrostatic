package io.github.teggr.electrostatic.site;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** Opt-in self-hosted analytics tracker (homelab-analytics compatible). */
@Data
@AllArgsConstructor
@NoArgsConstructor
@XmlAccessorType(XmlAccessType.FIELD)
public class Analytics {

    /** Public origin of the analytics deployment, e.g. https://analytics.example.com */
    private String trackerUrl;
    /** Public site key issued by the analytics deployment. */
    private String siteKey;
}
