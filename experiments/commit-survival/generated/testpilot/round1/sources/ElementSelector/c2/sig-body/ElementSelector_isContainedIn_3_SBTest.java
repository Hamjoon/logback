package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_isContainedIn_3_SBTest {

    @Test
    public void testIsContainedIn() {
        // selector that we will look for inside an ElementPath
        ElementSelector selector = new ElementSelector("configuration/appender");

        // 1. p == null should return false
        assertFalse("null ElementPath must return false", selector.isContainedIn(null));

        // 2. Path that contains the selector's stable string -> true
        ElementPath containingPath = new ElementPath("configuration/appender/file");
        assertTrue("Path containing selector should return true",
                selector.isContainedIn(containingPath));

        // 3. Path that does NOT contain the selector's stable string -> false
        ElementPath nonContainingPath = new ElementPath("configuration/logger");
        assertFalse("Path not containing selector should return false",
                selector.isContainedIn(nonContainingPath));

        // 4. Exact match should also return true
        ElementPath exactPath = new ElementPath("configuration/appender");
        assertTrue("Exact match should return true",
                selector.isContainedIn(exactPath));
    }
}
