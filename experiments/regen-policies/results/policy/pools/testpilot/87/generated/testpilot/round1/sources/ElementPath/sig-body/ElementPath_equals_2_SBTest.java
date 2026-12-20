package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_equals_2_SBTest {

    @Test
    public void testEquals() {
        // equal paths – same elements, same order
        ElementPath p1 = new ElementPath();
        p1.add("first");
        p1.add("second");
        ElementPath p2 = new ElementPath();
        p2.add("first");
        p2.add("second");

        assertTrue("Identical paths should be equal", p1.equals(p2));
        assertTrue("Equality must be symmetric", p2.equals(p1));
        assertTrue("Object must be equal to itself", p1.equals(p1));

        // comparison with null
        assertFalse("Path must not be equal to null", p1.equals(null));

        // comparison with an object of a different type
        assertFalse("Path must not be equal to a non‑ElementPath object", p1.equals("first"));

        // different size
        ElementPath p3 = new ElementPath();
        p3.add("first"); // only one element
        assertFalse("Paths of different sizes must not be equal", p1.equals(p3));

        // same size but different element values
        ElementPath p4 = new ElementPath();
        p4.add("first");
        p4.add("different");
        assertFalse("Paths with different element values must not be equal", p1.equals(p4));
    }
}
