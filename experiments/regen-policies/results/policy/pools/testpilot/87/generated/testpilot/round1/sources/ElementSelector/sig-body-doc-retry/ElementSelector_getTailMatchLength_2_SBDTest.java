package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SBDTest {

    @Test
    public void testGetTailMatchLength() {
        // selector with three components
        ElementSelector selector = new ElementSelector("a/b/c");

        // Tail matches the last two components ("b","c")
        ElementPath path1 = new ElementPath("x/b/c");
        assertEquals("Tail should match last two components", 2,
                selector.getTailMatchLength(path1));

        // Selector is a proper tail of the path (all three components match)
        // e.g., path ends with ".../a/b/c"
        ElementPath path2 = new ElementPath("x/a/b/c");
        assertEquals("Full selector should be a tail of the longer path", 3,
                selector.getTailMatchLength(path2));

        // No common tail components
        ElementPath path3 = new ElementPath("a/b/x");
        assertEquals("No common tail components should yield 0", 0,
                selector.getTailMatchLength(path3));

        // Null argument must be handled gracefully
        assertEquals("Null argument should yield 0", 0,
                selector.getTailMatchLength(null));
    }
}
