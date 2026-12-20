package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link ElementSelector#isContainedIn(ElementPath)}.
 */
public class ElementSelector_isContainedIn_3_SBTest {

    @Test
    public void testIsContainedIn() {
        // selector we are testing
        ElementSelector selector = new ElementSelector("appender");

        // ----- case 1: argument is null -> should return false
        assertFalse("null argument must yield false", selector.isContainedIn(null));

        // ----- case 2: ElementPath contains the selector's stable string -> true
        ElementPath pathContaining = new ElementPath();
        pathContaining.addElement("configuration");
        pathContaining.addElement("appender");
        assertTrue("path that contains selector should return true",
                selector.isContainedIn(pathContaining));

        // ----- case 3: ElementPath does NOT contain the selector's stable string -> false
        ElementPath pathNotContaining = new ElementPath();
        pathNotContaining.addElement("configuration");
        pathNotContaining.addElement("logger");
        assertFalse("path that does not contain selector should return false",
                selector.isContainedIn(pathNotContaining));
    }
}
