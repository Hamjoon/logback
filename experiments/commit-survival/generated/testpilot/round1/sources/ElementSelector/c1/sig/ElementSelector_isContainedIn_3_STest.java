package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_isContainedIn_3_STest {

    @Test
    public void testIsContainedIn() {
        // Build an ElementPath representing: configuration -> appender -> file
        ElementPath path = new ElementPath();
        path.addElement("configuration");
        path.addElement("appender");
        path.addElement("file");

        // 1. Selector that is a proper prefix of the path – should be contained
        ElementSelector selectorPrefix = new ElementSelector("configuration/appender");
        assertTrue("Selector 'configuration/appender' should be contained in the path",
                selectorPrefix.isContainedIn(path));

        // 2. Selector that exactly matches the path – should be contained
        ElementSelector selectorExact = new ElementSelector("configuration/appender/file");
        assertTrue("Selector 'configuration/appender/file' should be contained in the path",
                selectorExact.isContainedIn(path));

        // 3. Selector that is longer than the path – should NOT be contained
        ElementSelector selectorLong = new ElementSelector("configuration/appender/file/encoder");
        assertFalse("Selector longer than the path should not be contained",
                selectorLong.isContainedIn(path));

        // 4. Selector with a different root element – should NOT be contained
        ElementSelector selectorDifferentRoot = new ElementSelector("appender/file");
        assertFalse("Selector with a different root should not be contained",
                selectorDifferentRoot.isContainedIn(path));
    }
}
