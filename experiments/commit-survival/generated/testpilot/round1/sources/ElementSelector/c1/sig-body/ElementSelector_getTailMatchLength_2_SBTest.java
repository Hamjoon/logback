package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SBTest {

    @Test
    public void testGetTailMatchLength() {
        // 1. Null argument should yield 0
        ElementSelector selector = new ElementSelector("a/b/c");
        assertEquals("null argument must return 0", 0, selector.getTailMatchLength(null));

        // 2. Empty selector (no parts) should always return 0
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath anyPath = new ElementPath();
        anyPath.addElement("anything");
        assertEquals("empty selector must return 0", 0, emptySelector.getTailMatchLength(anyPath));

        // 3. Empty ElementPath should return 0
        ElementPath emptyPath = new ElementPath();
        assertEquals("empty path must return 0", 0, selector.getTailMatchLength(emptyPath));

        // 4. Full tail match (all parts match)
        ElementPath fullMatchPath = new ElementPath();
        fullMatchPath.addElement("a");
        fullMatchPath.addElement("b");
        fullMatchPath.addElement("c");
        assertEquals("full tail match should be 3", 3, selector.getTailMatchLength(fullMatchPath));

        // 5. Partial tail match (last two parts match)
        ElementPath partialMatchPath = new ElementPath();
        partialMatchPath.addElement("x");
        partialMatchPath.addElement("b");
        partialMatchPath.addElement("c");
        assertEquals("partial tail match should be 2", 2, selector.getTailMatchLength(partialMatchPath));

        // 6. No tail match (last part differs)
        ElementPath noMatchPath = new ElementPath();
        noMatchPath.addElement("a");
        noMatchPath.addElement("b");
        noMatchPath.addElement("z");
        assertEquals("no tail match should be 0", 0, selector.getTailMatchLength(noMatchPath));

        // 7. Selector longer than path – match limited by shorter length
        ElementSelector longerSelector = new ElementSelector("a/b/c/d");
        ElementPath shorterPath = new ElementPath();
        shorterPath.addElement("b");
        shorterPath.addElement("c");
        shorterPath.addElement("d");
        // only last three parts can match, so expected length is 3
        assertEquals("match limited by shorter path length", 3, longerSelector.getTailMatchLength(shorterPath));
    }
}
