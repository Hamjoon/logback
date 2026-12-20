package ch.qos.logback.core.joran.spi;

import ch.qos.logback.core.joran.spi.ElementSelector;
import ch.qos.logback.core.joran.spi.ElementPath;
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
        pathFull.addElement("a");
        pathFull.addElement("b");
        pathFull.addElement("c");
        pathFull.addElement("d"); // extra element, should be ignored for prefix match
        assertEquals("Full prefix match should be 3", 3,
                selectorFull.getPrefixMatchLength(pathFull));

        // Exact match (selector and path have the same length)
        ElementSelector selectorExact = new ElementSelector("x/y");
        ElementPath pathExact = new ElementPath();
        pathExact.addElement("x");
        pathExact.addElement("y");
        assertEquals("Exact match should be 2", 2,
                selectorExact.getPrefixMatchLength(pathExact));

        // Partial match (only first component matches)
        ElementSelector selectorPartial = new ElementSelector("p/q/r");
        ElementPath pathPartial = new ElementPath();
        pathPartial.addElement("p");
        pathPartial.addElement("z"); // diverges here
        pathPartial.addElement("r");
        assertEquals("Partial match should be 1", 1,
                selectorPartial.getPrefixMatchLength(pathPartial));

        // No match at all
        ElementSelector selectorNone = new ElementSelector("m/n");
        ElementPath pathNone = new ElementPath();
        pathNone.addElement("a");
        pathNone.addElement("b");
        assertEquals("No match should be 0", 0,
                selectorNone.getPrefixMatchLength(pathNone));
    }
}
