package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_fullPathMatch_1_STest {

    @Test
    public void testFullPathMatch() {
        // ---- positive case: exact match ----
        ElementSelector selectorExact = new ElementSelector("configuration/appender");
        ElementPath pathExact = new ElementPath();
        pathExact.getElementPath().add("configuration");
        pathExact.getElementPath().add("appender");
        assertTrue("Exact selector should match identical path", selectorExact.fullPathMatch(pathExact));

        // ---- negative case: missing element ----
        ElementPath pathShort = new ElementPath();
        pathShort.getElementPath().add("configuration"); // only one element
        assertFalse("Exact selector must not match a shorter path", selectorExact.fullPathMatch(pathShort));

        // ---- negative case: different element ----
        ElementPath pathDifferent = new ElementPath();
        pathDifferent.getElementPath().add("configuration");
        pathDifferent.getElementPath().add("logger"); // second element differs
        assertFalse("Exact selector must not match a path with different elements", selectorExact.fullPathMatch(pathDifferent));

        // ---- wildcard case: selector with wildcard should match any last element ----
        ElementSelector selectorWildcard = new ElementSelector("configuration/*");
        ElementPath pathWildcard = new ElementPath();
        pathWildcard.getElementPath().add("configuration");
        pathWildcard.getElementPath().add("anyAppenderName");
        assertTrue("Wildcard selector should match any last element", selectorWildcard.fullPathMatch(pathWildcard));

        // ---- wildcard negative: extra element beyond pattern length ----
        ElementPath pathTooLong = new ElementPath();
        pathTooLong.getElementPath().add("configuration");
        pathTooLong.getElementPath().add("appender");
        pathTooLong.getElementPath().add("extra");
        assertFalse("Wildcard selector must not match a path longer than the pattern", selectorWildcard.fullPathMatch(pathTooLong));
    }
}
