package ch.qos.logback.core.joran.spi;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ElementSelector#getPrefixMatchLength(ElementPath)}.
 */
public class ElementSelector_getPrefixMatchLength_4_SDTest {

    @Test
    public void testGetPrefixMatchLength() {
        // Full prefix match (selector is a prefix of the path)
        ElementSelector selectorFull = new ElementSelector("a/b/c");
        ElementPath pathFull = new ElementPath();
        pathFull.getElementList().add("a");
        pathFull.getElementList().add("b");
        pathFull.getElementList().add("c");
        pathFull.getElementList().add("d"); // extra element, should be ignored for prefix match
        assertEquals("Full prefix match should be 3", 3,
                selectorFull.getPrefixMatchLength(pathFull));

        // Exact match (selector and path have the same length)
        ElementSelector selectorExact = new ElementSelector("x/y");
        ElementPath pathExact = new ElementPath();
        pathExact.getElementList().add("x");
        pathExact.getElementList().add("y");
        assertEquals("Exact match should be 2", 2,
                selectorExact.getPrefixMatchLength(pathExact));

        // Partial match (only first component matches)
        ElementSelector selectorPartial = new ElementSelector("p/q/r");
        ElementPath pathPartial = new ElementPath();
        pathPartial.getElementList().add("p");
        pathPartial.getElementList().add("z"); // diverges here
        pathPartial.getElementList().add("r");
        assertEquals("Partial match should be 1", 1,
                selectorPartial.getPrefixMatchLength(pathPartial));

        // No match at all
        ElementSelector selectorNone = new ElementSelector("m/n");
        ElementPath pathNone = new ElementPath();
        pathNone.getElementList().add("a");
        pathNone.getElementList().add("b");
        assertEquals("No match should be 0", 0,
                selectorNone.getPrefixMatchLength(pathNone));
    }
}
