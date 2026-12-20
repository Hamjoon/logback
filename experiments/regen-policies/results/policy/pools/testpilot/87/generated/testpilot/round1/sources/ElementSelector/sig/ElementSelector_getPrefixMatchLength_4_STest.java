package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_STest {

    @Test
    public void testGetPrefixMatchLength() {
        // selector that expects two elements: configuration/appender
        ElementSelector selector = new ElementSelector("configuration/appender");

        // build a path that contains three elements: configuration, appender, file
        ElementPath path = new ElementPath();
        path.addElement("configuration");
        path.addElement("appender");
        path.addElement("file");

        // The prefix that matches the selector is the first two elements
        int matchLength = selector.getPrefixMatchLength(path);
        assertEquals("Expected two matching elements", 2, matchLength);

        // A selector that only matches the first element
        ElementSelector selector2 = new ElementSelector("configuration/logger");
        int matchLength2 = selector2.getPrefixMatchLength(path);
        assertEquals("Expected only the first element to match", 1, matchLength2);

        // A selector that does not match any element
        ElementSelector selector3 = new ElementSelector("service");
        int matchLength3 = selector3.getPrefixMatchLength(path);
        assertEquals("Expected no matching elements", 0, matchLength3);
    }
}
