package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SBTest {

    @Test
    public void testGetTailMatchLength() {
        // 1. Full tail match – selector and path share the same suffix
        ElementSelector selectorFull = new ElementSelector("a/b/c");
        ElementPath   pathFull     = new ElementPath("x/a/b/c");
        assertEquals("Full suffix should match all three parts", 3,
                selectorFull.getTailMatchLength(pathFull));

        // 2. Partial tail match – only the last two parts match
        ElementSelector selectorPartial = new ElementSelector("a/b/c");
        ElementPath   pathPartial     = new ElementPath("a/b/c/d");
        // suffix comparison: selector (c) vs path (d) → no match, so result is 0
        assertEquals("Only last two parts match", 0,
                selectorPartial.getTailMatchLength(pathPartial));

        // 3. Selector longer than path – match limited by the shorter list
        ElementSelector selectorLonger = new ElementSelector("a/b/c/d");
        ElementPath   pathShorter     = new ElementPath("b/c/d");
        // minLen = 3, compare from the end: d/d, c/c, b/b → three matches
        assertEquals("Selector longer than path, match limited to path length", 3,
                selectorLonger.getTailMatchLength(pathShorter));

        // 4. No common tail – first comparison from the end fails
        ElementSelector selectorNoMatch = new ElementSelector("x/y/z");
        ElementPath   pathNoMatch     = new ElementPath("a/b/c");
        assertEquals("No common tail should yield 0", 0,
                selectorNoMatch.getTailMatchLength(pathNoMatch));

        // 5. Null argument – should safely return 0
        assertEquals("Null path should yield 0", 0,
                selectorFull.getTailMatchLength(null));

        // 6. Empty selector – partList size 0 → always 0
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath   anyPath        = new ElementPath("any/value");
        assertEquals("Empty selector should yield 0", 0,
                emptySelector.getTailMatchLength(anyPath));

        // 7. Empty path – partList size 0 → always 0
        ElementSelector anySelector = new ElementSelector("a/b");
        ElementPath   emptyPath    = new ElementPath("");
        assertEquals("Empty path should yield 0", 0,
                anySelector.getTailMatchLength(emptyPath));
    }
}
