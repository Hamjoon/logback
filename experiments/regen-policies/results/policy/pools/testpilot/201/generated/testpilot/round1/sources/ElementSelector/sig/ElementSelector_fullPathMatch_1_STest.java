package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_fullPathMatch_1_STest {

    @Test
    public void testFullPathMatch() {
        // ---- positive case: exact match ----
        ElementSelector selectorExact = new ElementSelector("configuration/appender");
        ElementPath pathExact = new ElementPath();
        pathExact.addElement("configuration");
        pathExact.addElement("appender");
        assertTrue("Exact selector should match identical path", selectorExact.fullPathMatch(pathExact));

        // ---- negative case: missing element ----
        ElementPath pathShort = new ElementPath();
        pathShort.addElement("configuration"); // only one element
        assertFalse("Exact selector must not match a shorter path", selectorExact.fullPathMatch(pathShort));

        // ---- negative case: different element ----
        ElementPath pathDifferent = new ElementPath();
        pathDifferent.addElement("configuration");
        pathDifferent.addElement("logger"); // second element differs
        assertFalse("Exact selector must not match a path with different elements", selectorExact.fullPathMatch(pathDifferent));

        // ---- wildcard case: selector with wildcard should match any last element ----
        ElementSelector selectorWildcard = new ElementSelector("configuration/*");
        ElementPath pathWildcard = new ElementPath();
        pathWildcard.addElement("configuration");
        pathWildcard.addElement("anyAppenderName");
        assertTrue("Wildcard selector should match any last element", selectorWildcard.fullPathMatch(pathWildcard));

        // ---- wildcard negative: extra element beyond pattern length ----
        ElementPath pathTooLong = new ElementPath();
        pathTooLong.addElement("configuration");
        pathTooLong.addElement("appender");
        pathTooLong.addElement("extra");
        assertFalse("Wildcard selector must not match a path longer than the pattern", selectorWildcard.fullPathMatch(pathTooLong));
    }
}
