package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_equals_2_SBTest {

    @Test
    public void testEquals() {
        // empty paths are equal
        ElementPath empty1 = new ElementPath();
        ElementPath empty2 = new ElementPath();
        assertTrue(empty1.equals(empty2));
        assertTrue(empty2.equals(empty1));

        // null and different type are not equal
        assertFalse(empty1.equals(null));
        assertFalse(empty1.equals("not an ElementPath"));

        // paths with the same elements are equal
        ElementPath p1 = new ElementPath();
        ElementPath p2 = new ElementPath();
        p1.add("root");
        p1.add("child");
        p2.add("root");
        p2.add("child");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // paths with different element values are not equal
        ElementPath p3 = new ElementPath();
        p3.add("root");
        p3.add("different");
        assertFalse(p1.equals(p3));

        // paths with different sizes are not equal
        ElementPath p4 = new ElementPath();
        p4.add("root");
        assertFalse(p1.equals(p4));
    }
}
