package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_equals_2_SBTest {

    @Test
    public void testEquals() {
        // equal paths
        ElementPath p1 = new ElementPath();
        p1.add("a");
        p1.add("b");

        ElementPath p2 = new ElementPath();
        p2.add("a");
        p2.add("b");

        assertTrue("Identical element sequences should be equal", p1.equals(p2));
        assertTrue("Equality should be symmetric", p2.equals(p1));
        assertTrue("Object must be equal to itself", p1.equals(p1));

        // different size
        ElementPath p3 = new ElementPath();
        p3.add("a");
        assertFalse("Paths with different sizes must not be equal", p1.equals(p3));

        // same size, different element
        ElementPath p4 = new ElementPath();
        p4.add("a");
        p4.add("c");
        assertFalse("Paths with different elements must not be equal", p1.equals(p4));

        // null comparison
        assertFalse("Path must not be equal to null", p1.equals(null));

        // different type comparison
        assertFalse("Path must not be equal to an object of another type", p1.equals("some string"));
    }
}
