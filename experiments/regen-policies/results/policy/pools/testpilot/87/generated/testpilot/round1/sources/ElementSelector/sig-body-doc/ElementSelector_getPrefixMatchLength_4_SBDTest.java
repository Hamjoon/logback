package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_SBDTest {

    @Test
    public void testGetPrefixMatchLength() {
        // 1. Identical selector and path – full match
        ElementSelector selectorFull = new ElementSelector("a/b/c");
        ElementPath pathFull = new ElementPath("a/b/c");
        assertEquals("Full match should return the length of the whole selector",
                3, selectorFull.getPrefixMatchLength(pathFull));

        // 2. Selector longer than path – match stops at the shorter length
        ElementSelector selectorLong = new ElementSelector("a/b/c/d");
        ElementPath pathShort = new ElementPath("a/b/e");
        assertEquals("Common prefix of length 2 should be reported",
                2, selectorLong.getPrefixMatchLength(pathShort));

        // 3. No common prefix – should return 0
        ElementSelector selectorNoMatch = new ElementSelector("x/y");
        ElementPath pathNoMatch = new ElementPath("a/b");
        assertEquals("No common prefix should yield 0",
                0, selectorNoMatch.getPrefixMatchLength(pathNoMatch));

        // 4. Null argument – defensive check returns 0
        assertEquals("Null argument should yield 0",
                0, selectorFull.getPrefixMatchLength(null));

        // 5. Empty selector or path – also yields 0
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath emptyPath = new ElementPath("");
        assertEquals("Empty selector and path should yield 0",
                0, emptySelector.getPrefixMatchLength(emptyPath));
    }
}
