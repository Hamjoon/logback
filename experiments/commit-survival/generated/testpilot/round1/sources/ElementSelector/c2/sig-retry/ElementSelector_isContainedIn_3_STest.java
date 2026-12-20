package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_isContainedIn_3_STest {

    @Test
    public void testIsContainedIn() {
        // Positive case: the selector path is exactly the same as the element path
        ElementSelector selectorExact = new ElementSelector("configuration/appender");
        ElementPath pathExact = new ElementPath("configuration", "appender");
        assertTrue("Selector should be contained when paths match exactly",
                selectorExact.isContainedIn(pathExact));

        // Positive case: the selector path is a prefix of the element path
        ElementSelector selectorPrefix = new ElementSelector("configuration");
        ElementPath pathLonger = new ElementPath("configuration", "appender", "file");
        assertTrue("Selector should be contained when it is a prefix of the element path",
                selectorPrefix.isContainedIn(pathLonger));

        // Negative case: the selector path is longer than the element path
        ElementSelector selectorLonger = new ElementSelector("configuration/appender/file");
        ElementPath pathShorter = new ElementPath("configuration", "appender");
        assertFalse("Selector should not be contained when it is longer than the element path",
                selectorLonger.isContainedIn(pathShorter));

        // Negative case: the selector path diverges from the element path
        ElementSelector selectorDifferent = new ElementSelector("configuration/logger");
        ElementPath pathDifferent = new ElementPath("configuration", "appender");
        assertFalse("Selector should not be contained when paths diverge",
                selectorDifferent.isContainedIn(pathDifferent));
    }
}
