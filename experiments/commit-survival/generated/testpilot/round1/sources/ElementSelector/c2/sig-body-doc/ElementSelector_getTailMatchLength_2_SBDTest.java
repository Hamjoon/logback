package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SBDTest {

    @Test
    public void testGetTailMatchLength() {
        // selector that ends with "appender/file"
        ElementSelector selector = new ElementSelector("appender/file");

        // Path that shares the two tail components "appender/file"
        ElementPath matchingPath = new ElementPath("configuration/appender/file");
        assertEquals("Tail match length should be 2 when both components match",
                2, selector.getTailMatchLength(matchingPath));

        // Path that shares no tail components (last component differs)
        ElementPath nonMatchingPath = new ElementPath("configuration/appender/console");
        assertEquals("Tail match length should be 0 when the last component differs",
                0, selector.getTailMatchLength(nonMatchingPath));

        // Null argument must be handled gracefully
        assertEquals("Tail match length should be 0 for a null argument",
                0, selector.getTailMatchLength(null));
    }
}
