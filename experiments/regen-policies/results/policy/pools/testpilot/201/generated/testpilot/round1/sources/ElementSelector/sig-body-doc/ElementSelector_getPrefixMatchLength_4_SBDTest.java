package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_SBDTest {

    @Test
    public void testGetPrefixMatchLength() {
        // Normal case – some common prefix
        ElementSelector selector = new ElementSelector("a/b/c");
        ElementPath path = new ElementPath("a/b/d/e");
        assertEquals("Prefix length should be 2 (a,b)", 2, selector.getPrefixMatchLength(path));

        // Null argument – should return 0
        assertEquals("Null argument must yield 0", 0, selector.getPrefixMatchLength(null));

        // Empty selector – no parts, any path yields 0
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath anyPath = new ElementPath("x/y");
        assertEquals("Empty selector must yield 0", 0, emptySelector.getPrefixMatchLength(anyPath));

        // Selector longer than path – match only up to the shorter length
        ElementSelector longerSelector = new ElementSelector("a/b/c/d");
        ElementPath shorterPath = new ElementPath("a/b");
        assertEquals("Match limited by shorter path (2)", 2, longerSelector.getPrefixMatchLength(shorterPath));

        // No common prefix – should be 0
        ElementSelector selectorNoMatch = new ElementSelector("x/y");
        ElementPath pathNoMatch = new ElementPath("a/b");
        assertEquals("No common prefix must yield 0", 0, selectorNoMatch.getPrefixMatchLength(pathNoMatch));
    }
}
