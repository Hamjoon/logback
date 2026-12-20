package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_equals_2_SBTest {

    @Test
    public void testEquals() {
        // equal paths
        ElementPath p1 = new ElementPath();
        p1.addElement("a");
        p1.addElement("b");

        ElementPath p2 = new ElementPath();
        p2.addElement("a");
        p2.addElement("b");

        assertTrue("Identical element sequences should be equal", p1.equals(p2));
        assertTrue("Equality should be symmetric", p2.equals(p1));
        assertTrue("Object must be equal to itself", p1.equals(p1));

        // different size
        ElementPath p3 = new ElementPath();
        p3.addElement("a");
        assertFalse("Paths with different sizes must not be equal", p1.equals(p3));

        // same size, different element
        ElementPath p4 = new ElementPath();
        p4.addElement("a");
        p4.addElement("c");
        assertFalse("Paths with different elements must not be equal", p1.equals(p4));

        // null comparison
        assertFalse("Path must not be equal to null", p1.equals(null));

        // different type comparison
        assertFalse("Path must not be equal to an object of another type", p1.equals("some string"));
    }
}
