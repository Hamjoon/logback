package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_fullPathMatch_1_SBTest {

    @Test
    public void testFullPathMatch() {
        // Create a selector that expects exactly two elements: "configuration" and "appender"
        ElementSelector selector = new ElementSelector("configuration/appender");

        // Build a matching ElementPath
        ElementPath matchingPath = new ElementPath();
        matchingPath.addElement("configuration");
        matchingPath.addElement("appender");

        // Should match because size and each element are identical
        assertTrue("Exact matching path should return true", selector.fullPathMatch(matchingPath));

        // Build a path that is longer (size mismatch)
        ElementPath longerPath = new ElementPath();
        longerPath.addElement("configuration");
        longerPath.addElement("appender");
        longerPath.addElement("encoder");

        // Should not match because the selector expects only two elements
        assertFalse("Longer path should return false due to size mismatch", selector.fullPathMatch(longerPath));

        // Build a path that has the same size but a different element
        ElementPath differentElementPath = new ElementPath();
        differentElementPath.addElement("configuration");
        differentElementPath.addElement("filter");

        // Should not match because the second element differs
        assertFalse("Path with different element should return false", selector.fullPathMatch(differentElementPath));
    }
}
