package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_STest {

    @Test
    public void testGetTailMatchLength() {
        // selector with three elements: a/b/c
        ElementSelector selector = new ElementSelector("a/b/c");

        // 1. Exact match
        ElementPath pathExact = new ElementPath();
        pathExact.addElement("a");
        pathExact.addElement("b");
        pathExact.addElement("c");
        assertEquals("Exact match should return full length", 3, selector.getTailMatchLength(pathExact));

        // 2. Path with a leading element (tail match of 3)
        ElementPath pathWithPrefix = new ElementPath();
        pathWithPrefix.addElement("x");
        pathWithPrefix.addElement("a");
        pathWithPrefix.addElement("b");
        pathWithPrefix.addElement("c");
        assertEquals("Prefix should not affect tail match", 3, selector.getTailMatchLength(pathWithPrefix));

        // 3. Path shorter than selector but matching suffix (tail match of 2)
        ElementPath pathShorter = new ElementPath();
        pathShorter.addElement("b");
        pathShorter.addElement("c");
        assertEquals("Suffix match with shorter path", 2, selector.getTailMatchLength(pathShorter));

        // 4. Path where last element mismatches (tail match of 0)
        ElementPath pathMismatch = new ElementPath();
        pathMismatch.addElement("a");
        pathMismatch.addElement("b");
        pathMismatch.addElement("d");
        assertEquals("Mismatching last element should give 0", 0, selector.getTailMatchLength(pathMismatch));

        // 5. Path longer than selector but last element mismatches (tail match of 0)
        ElementPath pathLongMismatch = new ElementPath();
        pathLongMismatch.addElement("a");
        pathLongMismatch.addElement("b");
        pathLongMismatch.addElement("c");
        pathLongMismatch.addElement("d");
        assertEquals("Longer path with mismatching tail should give 0", 0, selector.getTailMatchLength(pathLongMismatch));

        // 6. Empty path (tail match of 0)
        ElementPath emptyPath = new ElementPath();
        assertEquals("Empty path should give 0", 0, selector.getTailMatchLength(emptyPath));

        // 7. Empty selector (tail match always 0 regardless of path)
        ElementSelector emptySelector = new ElementSelector("");
        ElementPath anyPath = new ElementPath();
        anyPath.addElement("any");
        anyPath.addElement("thing");
        assertEquals("Empty selector should always return 0", 0, emptySelector.getTailMatchLength(anyPath));
    }
}
