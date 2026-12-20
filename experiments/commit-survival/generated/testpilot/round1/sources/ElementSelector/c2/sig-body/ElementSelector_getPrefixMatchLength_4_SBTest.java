package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_SBTest {

    @Test
    public void testGetPrefixMatchLength() {
        // 1. Null argument should yield 0
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals(0, selector.getPrefixMatchLength(null));

        // 2. Exact match (both have same parts)
        ElementPath exactPath = new ElementPath("a/b");
        assertEquals(2, selector.getPrefixMatchLength(exactPath));

        // 3. Selector is a prefix of the path (partial match)
        ElementPath longerPath = new ElementPath("a/b/c/d");
        assertEquals(2, selector.getPrefixMatchLength(longerPath));

        // 4. Selector longer than the path (path is a prefix of selector)
        ElementSelector longerSelector = new ElementSelector("a/b/c/d");
        ElementPath shorterPath = new ElementPath("a/b");
        assertEquals(2, longerSelector.getPrefixMatchLength(shorterPath));

        // 5. No common prefix at all
        ElementPath unrelatedPath = new ElementPath("x/y");
        assertEquals(0, selector.getPrefixMatchLength(unrelatedPath));
    }
}
