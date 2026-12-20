package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_SBTest {

    @Test
    public void testGetPrefixMatchLength() {
        // 1. Null argument should return 0
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals("Null argument should yield 0", 0, selector.getPrefixMatchLength(null));

        // 2. Empty selector (no parts) should return 0 regardless of path
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath anyPath = new ElementPath("x/y");
        assertEquals("Empty selector should yield 0", 0, emptySelector.getPrefixMatchLength(anyPath));

        // 3. Empty path should return 0 regardless of selector
        ElementPath emptyPath = new ElementPath("");
        assertEquals("Empty path should yield 0", 0, selector.getPrefixMatchLength(emptyPath));

        // 4. Full match where selector is a prefix of the path
        ElementSelector selAB = new ElementSelector("a/b");
        ElementPath pathABC = new ElementPath("a/b/c");
        assertEquals("Selector 'a/b' is a prefix of 'a/b/c' → match length 2",
                2, selAB.getPrefixMatchLength(pathABC));

        // 5. Full match where path is a prefix of the selector
        ElementSelector selABC = new ElementSelector("a/b/c");
        ElementPath pathABForSelABC = new ElementPath("a/b");
        assertEquals("Path 'a/b' is a prefix of selector 'a/b/c' → match length 2",
                2, selABC.getPrefixMatchLength(pathABForSelABC));

        // 6. Partial match (first element matches, second differs)
        ElementSelector selAX = new ElementSelector("a/x");
        ElementPath pathABForSelAX = new ElementPath("a/b");
        assertEquals("Only first element matches → match length 1",
                1, selAX.getPrefixMatchLength(pathABForSelAX));

        // 7. No match at all
        ElementSelector selXY = new ElementSelector("x/y");
        ElementPath pathAB2 = new ElementPath("a/b");
        assertEquals("No elements match → match length 0",
                0, selXY.getPrefixMatchLength(pathAB2));

        // 8. Case sensitivity check
        ElementSelector selCase = new ElementSelector("A/B");
        ElementPath pathCase = new ElementPath("a/b");
        assertEquals("Case-sensitive mismatch → match length 0",
                0, selCase.getPrefixMatchLength(pathCase));
    }
}
