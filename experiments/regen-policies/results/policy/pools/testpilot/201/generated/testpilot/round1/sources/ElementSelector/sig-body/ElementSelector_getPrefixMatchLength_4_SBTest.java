package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_SBTest {

    @Test
    public void testGetPrefixMatchLength() {
        // 1. Null argument should yield 0
        ElementSelector selector1 = new ElementSelector("any");
        assertEquals("Null argument must return 0", 0, selector1.getPrefixMatchLength(null));

        // 2. Empty selector (no parts) vs non‑empty path → 0
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath pathA = new ElementPath("a/b");
        assertEquals("Empty selector must return 0", 0, emptySelector.getPrefixMatchLength(pathA));

        // 3. Full match where selector is a prefix of the path
        ElementSelector selector2 = new ElementSelector("a/b/c");
        ElementPath pathB = new ElementPath("a/b/c/d/e");
        assertEquals("Full prefix match length should be 3", 3, selector2.getPrefixMatchLength(pathB));

        // 4. Partial match – only first element matches
        ElementSelector selector3 = new ElementSelector("a/b");
        ElementPath pathC = new ElementPath("a/x/y");
        assertEquals("Partial match length should be 1", 1, selector3.getPrefixMatchLength(pathC));

        // 5. No match at all
        ElementSelector selector4 = new ElementSelector("x/y");
        ElementPath pathD = new ElementPath("a/b/c");
        assertEquals("No match should return 0", 0, selector4.getPrefixMatchLength(pathD));

        // 6. Selector longer than path – match limited by shorter path
        ElementSelector selector5 = new ElementSelector("a/b/c/d");
        ElementPath pathE = new ElementPath("a/b");
        assertEquals("Match limited by shorter path should be 2", 2, selector5.getPrefixMatchLength(pathE));
    }
}
