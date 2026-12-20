package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_isContainedIn_3_STest {

    @Test
    public void testIsContainedIn() {
        // A selector that matches the path "configuration/appender"
        ElementSelector selector = new ElementSelector("configuration/appender");

        // -----------------------------------------------------------------
        // Positive case: the exact same path
        // -----------------------------------------------------------------
        ElementPath exactPath = new ElementPath();
        exactPath.getElementPath().add("configuration");
        exactPath.getElementPath().add("appender");
        assertTrue("Selector should be contained in the exact matching path",
                selector.isContainedIn(exactPath));

        // -----------------------------------------------------------------
        // Positive case: a longer path that contains the selector as a suffix
        // -----------------------------------------------------------------
        ElementPath longerPath = new ElementPath();
        longerPath.getElementPath().add("someRoot");
        longerPath.getElementPath().add("configuration");
        longerPath.getElementPath().add("appender");
        assertTrue("Selector should be contained in a longer path that ends with the selector",
                selector.isContainedIn(longerPath));

        // -----------------------------------------------------------------
        // Negative case: path missing the last element
        // -----------------------------------------------------------------
        ElementPath missingLast = new ElementPath();
        missingLast.getElementPath().add("configuration");
        assertFalse("Selector should NOT be contained when the last element is missing",
                selector.isContainedIn(missingLast));

        // -----------------------------------------------------------------
        // Negative case: completely unrelated path
        // -----------------------------------------------------------------
        ElementPath unrelated = new ElementPath();
        unrelated.getElementPath().add("foo");
        unrelated.getElementPath().add("bar");
        assertFalse("Selector should NOT be contained in an unrelated path",
                selector.isContainedIn(unrelated));
    }
}
