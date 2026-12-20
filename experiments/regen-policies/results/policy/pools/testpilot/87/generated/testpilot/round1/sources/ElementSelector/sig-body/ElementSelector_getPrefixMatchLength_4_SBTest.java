package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_SBTest {

    @Test
    public void testGetPrefixMatchLength() {
        // 1. Null argument should yield 0
        ElementSelector selector = new ElementSelector("a/b/c");
        assertEquals("Null argument must return 0", 0, selector.getPrefixMatchLength(null));

        // 2. Exact match – full length
        ElementPath pathExact = new ElementPath("a/b/c");
        assertEquals("Exact match should return full length", 3, selector.getPrefixMatchLength(pathExact));

        // 3. Selector longer than path – match up to path length
        ElementPath pathShorter = new ElementPath("a/b");
        assertEquals("Selector longer than path should match up to path length", 2,
                selector.getPrefixMatchLength(pathShorter));

        // 4. Path longer than selector – match up to selector length
        ElementSelector selectorShort = new ElementSelector("a/b");
        ElementPath pathLonger = new ElementPath("a/b/c/d");
        assertEquals("Path longer than selector should match up to selector length", 2,
                selectorShort.getPrefixMatchLength(pathLonger));

        // 5. No common prefix – should return 0
        ElementSelector selectorNoMatch = new ElementSelector("x/y");
        ElementPath pathNoMatch = new ElementPath("a/b");
        assertEquals("No common prefix must return 0", 0,
                selectorNoMatch.getPrefixMatchLength(pathNoMatch));

        // 6. Partial match – stop at first mismatch
        ElementSelector selectorPartial = new ElementSelector("a/b/x");
        ElementPath pathPartial = new ElementPath("a/b/c");
        assertEquals("Partial match should stop at first mismatch", 2,
                selectorPartial.getPrefixMatchLength(pathPartial));

        // 7. Empty selector – always 0
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath anyPath = new ElementPath("any/value");
        assertEquals("Empty selector must return 0", 0, emptySelector.getPrefixMatchLength(anyPath));

        // 8. Empty path – always 0
        ElementSelector anySelector = new ElementSelector("a/b");
        ElementPath emptyPath = new ElementPath("");
        assertEquals("Empty path must return 0", 0, anySelector.getPrefixMatchLength(emptyPath));
    }
}
