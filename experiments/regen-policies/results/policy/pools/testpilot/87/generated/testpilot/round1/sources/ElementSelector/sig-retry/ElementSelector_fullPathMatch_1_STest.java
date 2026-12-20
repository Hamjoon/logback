package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_fullPathMatch_1_STest {

    @Test
    public void testFullPathMatch() {
        // A selector that expects the full path "configuration/appender"
        ElementSelector selector = new ElementSelector("configuration/appender");

        // Build a matching ElementPath: configuration -> appender
        ElementPath matchingPath = new ElementPath();
        matchingPath.add("configuration");
        matchingPath.add("appender");

        // The selector should report a full path match
        assertTrue("Selector should match the full path", selector.fullPathMatch(matchingPath));

        // Build a non‑matching ElementPath: configuration -> logger
        ElementPath nonMatchingPath = new ElementPath();
        nonMatchingPath.add("configuration");
        nonMatchingPath.add("logger");

        // The selector should not match this path
        assertFalse("Selector should not match a different path", selector.fullPathMatch(nonMatchingPath));

        // Build a shorter path: only "configuration"
        ElementPath shortPath = new ElementPath();
        shortPath.add("configuration");

        // The selector expects the full path, so a shorter path must not match
        assertFalse("Selector should not match a shorter path", selector.fullPathMatch(shortPath));

        // Build a longer path: configuration -> appender -> encoder
        ElementPath longerPath = new ElementPath();
        longerPath.add("configuration");
        longerPath.add("appender");
        longerPath.add("encoder");

        // fullPathMatch requires an exact match, so a longer path must not match
        assertFalse("Selector should not match a longer path", selector.fullPathMatch(longerPath));
    }
}
