package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_equals_2_SBTest {

    @Test
    public void testEquals() {
        // two identical paths
        ElementPath p1 = new ElementPath();
        p1.add("a");
        p1.add("b");

        ElementPath p2 = new ElementPath();
        p2.add("a");
        p2.add("b");

        // reflexive
        assertTrue(p1.equals(p1));
        // symmetric and content‑based equality
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // different size
        ElementPath p3 = new ElementPath();
        p3.add("a");
        assertFalse(p1.equals(p3));

        // same size, different element
        ElementPath p4 = new ElementPath();
        p4.add("a");
        p4.add("c");
        assertFalse(p1.equals(p4));

        // null comparison
        assertFalse(p1.equals(null));

        // comparison with an unrelated type
        assertFalse(p1.equals("not an ElementPath"));
    }
}
