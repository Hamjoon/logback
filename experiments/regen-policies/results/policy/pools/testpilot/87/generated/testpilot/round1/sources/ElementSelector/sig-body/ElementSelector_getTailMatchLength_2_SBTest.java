package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SBTest {

    @Test
    public void testGetTailMatchLength() {
        // 1. Null argument should yield 0
        ElementSelector selector = new ElementSelector("a/b/c");
        assertEquals("null argument", 0, selector.getTailMatchLength(null));

        // 2. Exact match – all parts match, length equals selector size
        ElementPath exactPath = new ElementPath("a/b/c");
        assertEquals("exact match", 3, selector.getTailMatchLength(exactPath));

        // 3. Partial tail match – only the last two parts match
        ElementPath partialPath = new ElementPath("x/b/c");
        assertEquals("partial tail match", 2, selector.getTailMatchLength(partialPath));

        // 4. No tail match – nothing matches at the end
        ElementPath noMatchPath = new ElementPath("x/y/z");
        assertEquals("no tail match", 0, selector.getTailMatchLength(noMatchPath));

        // 5. Selector longer than path – match limited by the shorter (path) length
        ElementSelector longerSelector = new ElementSelector("a/b/c/d");
        ElementPath shorterPath = new ElementPath("b/c/d");
        // The common tail is "b/c/d" → length 3
        assertEquals("selector longer than path", 3, longerSelector.getTailMatchLength(shorterPath));
    }
}
