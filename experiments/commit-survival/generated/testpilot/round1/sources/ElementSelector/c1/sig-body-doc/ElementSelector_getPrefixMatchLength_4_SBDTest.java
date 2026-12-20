package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
import org.junit.Test;

import static org.junit.Assert.*;

public class ElementSelector_getPrefixMatchLength_4_SBDTest {

    @Test
    public void testGetPrefixMatchLength() {
        // 1. Normal full match
        ElementSelector selectorFull = new ElementSelector("a/b/c");
        ElementPath pathFull = new ElementPath();
        pathFull.addElement("a");
        pathFull.addElement("b");
        pathFull.addElement("c");
        assertEquals("Full prefix match should be 3", 3,
                selectorFull.getPrefixMatchLength(pathFull));

        // 2. Partial match (different length, common prefix of length 2)
        ElementSelector selectorPartial = new ElementSelector("a/b/c/d");
        ElementPath pathPartial = new ElementPath();
        pathPartial.addElement("a");
        pathPartial.addElement("b");
        pathPartial.addElement("x");
        assertEquals("Partial prefix match should be 2", 2,
                selectorPartial.getPrefixMatchLength(pathPartial));

        // 3. No match at all
        ElementSelector selectorNone = new ElementSelector("x/y/z");
        ElementPath pathNone = new ElementPath();
        pathNone.addElement("a");
        pathNone.addElement("b");
        assertEquals("No common prefix should yield 0", 0,
                selectorNone.getPrefixMatchLength(pathNone));

        // 4. Null argument – should safely return 0
        assertEquals("Null argument should yield 0", 0,
                selectorFull.getPrefixMatchLength(null));

        // 5. Empty selector (no parts) – any path yields 0
        ElementSelector selectorEmpty = new ElementSelector("");
        ElementPath anyPath = new ElementPath();
        anyPath.addElement("anything");
        assertEquals("Empty selector should yield 0", 0,
                selectorEmpty.getPrefixMatchLength(anyPath));

        // 6. Empty path – any selector yields 0
        ElementPath emptyPath = new ElementPath(); // no elements added
        assertEquals("Empty path should yield 0", 0,
                selectorFull.getPrefixMatchLength(emptyPath));
    }
}
