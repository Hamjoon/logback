package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementSelector_getTailMatchLength_2_SDTest {

    @Test
    public void testGetTailMatchLength() {
        // exact match – all components match, tail length should be the full length
        ElementSelector selectorExact = new ElementSelector("a/b/c");
        ElementPath pathExact = new ElementPath();
        pathExact.addElement("a");
        pathExact.addElement("b");
        pathExact.addElement("c");
        assertEquals(3, selectorExact.getTailMatchLength(pathExact));

        // partial tail match – only the last two components match
        ElementSelector selectorPartial = new ElementSelector("a/b/c");
        ElementPath pathPartial = new ElementPath();
        pathPartial.addElement("x");
        pathPartial.addElement("b");
        pathPartial.addElement("c");
        assertEquals(2, selectorPartial.getTailMatchLength(pathPartial));

        // no tail match – nothing in common at the end
        ElementSelector selectorNone = new ElementSelector("a/b/c");
        ElementPath pathNone = new ElementPath();
        pathNone.addElement("x");
        pathNone.addElement("y");
        pathNone.addElement("z");
        assertEquals(0, selectorNone.getTailMatchLength(pathNone));

        // selector longer than the path – the longest possible tail that matches is returned
        ElementSelector selectorLong = new ElementSelector("a/b/c/d");
        ElementPath pathShort = new ElementPath();
        pathShort.addElement("b");
        pathShort.addElement("c");
        pathShort.addElement("d");
        // selector's tail "b/c/d" matches the whole path, length = 3
        assertEquals(3, selectorLong.getTailMatchLength(pathShort));
    }
}
