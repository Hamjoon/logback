package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SDTest {

    @Test
    public void testGetTailMatchLength() {
        // Build an ElementPath: x/a/b/c
        ElementPath path = new ElementPath();
        path.addElement("x");
        path.addElement("a");
        path.addElement("b");
        path.addElement("c");

        // Exact match – tail length should be 3 (a/b/c)
        ElementSelector selectorExact = new ElementSelector("a/b/c");
        assertEquals("Exact tail match failed", 3, selectorExact.getTailMatchLength(path));

        // Partial match – tail length should be 2 (b/c)
        ElementSelector selectorPartial = new ElementSelector("b/c");
        assertEquals("Partial tail match failed", 2, selectorPartial.getTailMatchLength(path));

        // No match – tail length should be 0
        ElementSelector selectorNone = new ElementSelector("d/e");
        assertEquals("No tail match should return 0", 0, selectorNone.getTailMatchLength(path));
    }
}
