package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_fullPathMatch_1_STest {

    @Test
    public void testFullPathMatch() {
        // Exact match case
        ElementSelector exactSelector = new ElementSelector("configuration/appender");
        ElementPath exactPath = ElementPath.parse("configuration/appender");
        assertTrue("Exact selector should match exact path", exactSelector.fullPathMatch(exactPath));

        // Mismatch case (different element)
        ElementPath mismatchedPath = ElementPath.parse("configuration/logger");
        assertFalse("Exact selector should not match a different path", exactSelector.fullPathMatch(mismatchedPath));

        // Wildcard match case
        ElementSelector wildcardSelector = new ElementSelector("configuration/*");
        ElementPath wildcardPath = ElementPath.parse("configuration/appender");
        assertTrue("Wildcard selector should match any single child element", wildcardSelector.fullPathMatch(wildcardPath));

        // Wildcard should NOT match deeper hierarchy than one level
        ElementPath deeperPath = ElementPath.parse("configuration/appender/encoder");
        assertFalse("Wildcard selector should not match a path deeper than one level", wildcardSelector.fullPathMatch(deeperPath));

        // Full deep match case
        ElementSelector deepSelector = new ElementSelector("configuration/appender/encoder");
        ElementPath deepMatchPath = ElementPath.parse("configuration/appender/encoder");
        assertTrue("Deep selector should match the full deep path", deepSelector.fullPathMatch(deepMatchPath));
    }
}
