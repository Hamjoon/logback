package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SBTest {

    @Test
    public void testGetTailMatchLength() {
        // 1. null argument → 0
        ElementSelector selector = new ElementSelector("a/b");
        assertEquals("null argument should yield 0", 0, selector.getTailMatchLength(null));

        // 2. empty selector → 0 (any non‑empty path)
        ElementSelector emptySel = new ElementSelector("");
        ElementPath nonEmptyPath = new ElementPath("a/b");
        assertEquals("empty selector should yield 0", 0, emptySel.getTailMatchLength(nonEmptyPath));

        // 3. empty path → 0 (any non‑empty selector)
        ElementSelector nonEmptySel = new ElementSelector("a/b");
        ElementPath emptyPath = new ElementPath("");
        assertEquals("empty path should yield 0", 0, nonEmptySel.getTailMatchLength(emptyPath));

        // 4. selector shorter than path, full tail match → length of selector
        ElementSelector selShort = new ElementSelector("b/c");
        ElementPath longerPath = new ElementPath("a/b/c");
        assertEquals("full tail match when selector is shorter", 2, selShort.getTailMatchLength(longerPath));

        // 5. selector and path same length, full match → length
        ElementSelector selSame = new ElementSelector("a/b/c");
        ElementPath pathSame = new ElementPath("a/b/c");
        assertEquals("full match of equal length", 3, selSame.getTailMatchLength(pathSame));

        // 6. partial tail match (last two parts equal) → 2
        ElementSelector selPartial = new ElementSelector("x/b/c");
        ElementPath pathPartial = new ElementPath("a/b/c");
        assertEquals("partial tail match should return matching tail length", 2, selPartial.getTailMatchLength(pathPartial));

        // 7. mismatch at the tail → 0
        ElementSelector selMismatch = new ElementSelector("a/b/d");
        ElementPath pathMismatch = new ElementPath("a/b/c");
        assertEquals("mismatch at tail should yield 0", 0, selMismatch.getTailMatchLength(pathMismatch));
    }
}
