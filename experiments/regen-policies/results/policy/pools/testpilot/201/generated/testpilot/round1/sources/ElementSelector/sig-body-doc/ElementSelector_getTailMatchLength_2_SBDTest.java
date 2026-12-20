package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SBDTest {

    @Test
    public void testGetTailMatchLength() {
        // Full match – all components are equal
        ElementSelector selectorFull = new ElementSelector("a/b");
        ElementPath pathFull = new ElementPath("a/b");
        assertEquals("Full match should return the size of the selector", 2,
                selectorFull.getTailMatchLength(pathFull));

        // Partial tail match – only the last two components match
        ElementSelector selectorPartial = new ElementSelector("a/b/c");
        ElementPath pathPartial = new ElementPath("x/b/c");
        assertEquals("Partial tail match should return 2", 2,
                selectorPartial.getTailMatchLength(pathPartial));

        // No tail match – last components differ
        ElementSelector selectorNone = new ElementSelector("a/b/c");
        ElementPath pathNone = new ElementPath("a/b/x");
        assertEquals("No tail match should return 0", 0,
                selectorNone.getTailMatchLength(pathNone));

        // Null argument – must return 0
        assertEquals("Null argument should return 0", 0,
                selectorFull.getTailMatchLength(null));

        // Empty selector – cannot match anything
        ElementSelector selectorEmpty = new ElementSelector("");
        ElementPath pathNonEmpty = new ElementPath("a/b");
        assertEquals("Empty selector should return 0", 0,
                selectorEmpty.getTailMatchLength(pathNonEmpty));

        // Empty path – cannot match anything
        ElementSelector selectorNonEmpty = new ElementSelector("a/b");
        ElementPath pathEmpty = new ElementPath("");
        assertEquals("Empty path should return 0", 0,
                selectorNonEmpty.getTailMatchLength(pathEmpty));
    }
}
