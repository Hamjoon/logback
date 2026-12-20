package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_fullPathMatch_1_STest {

    @Test
    public void testFullPathMatch() {
        // Exact match case
        ElementSelector exactSelector = new ElementSelector("configuration/appender");
        ElementPath exactPath = new ElementPath();
        exactPath.addElement("configuration");
        exactPath.addElement("appender");
        assertTrue("Exact selector should match exact path", exactSelector.fullPathMatch(exactPath));

        // Mismatch case (different element)
        ElementPath mismatchedPath = new ElementPath();
        mismatchedPath.addElement("configuration");
        mismatchedPath.addElement("logger");
        assertFalse("Exact selector should not match a different path", exactSelector.fullPathMatch(mismatchedPath));

        // Wildcard match case
        ElementSelector wildcardSelector = new ElementSelector("configuration/*");
        ElementPath wildcardPath = new ElementPath();
        wildcardPath.addElement("configuration");
        wildcardPath.addElement("appender");
        assertTrue("Wildcard selector should match any single child element", wildcardSelector.fullPathMatch(wildcardPath));

        // Wildcard should NOT match deeper hierarchy than one level
        ElementPath deeperPath = new ElementPath();
        deeperPath.addElement("configuration");
        deeperPath.addElement("appender");
        deeperPath.addElement("encoder");
        assertFalse("Wildcard selector should not match a path deeper than one level", wildcardSelector.fullPathMatch(deeperPath));

        // Full deep match case
        ElementSelector deepSelector = new ElementSelector("configuration/appender/encoder");
        ElementPath deepMatchPath = new ElementPath();
        deepMatchPath.addElement("configuration");
        deepMatchPath.addElement("appender");
        deepMatchPath.addElement("encoder");
        assertTrue("Deep selector should match the full deep path", deepSelector.fullPathMatch(deepMatchPath));
    }
}
