package ch.qos.logback.core.joran.spi;

import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_equals_2_STest {

    @Test
    public void testEquals() {
        // two paths with identical element sequences
        ElementPath p1 = new ElementPath("root", "child", "leaf");
        ElementPath p2 = new ElementPath("root", "child", "leaf");

        // a path that is a prefix of p1
        ElementPath p3 = new ElementPath("root", "child");

        // a path that differs in the middle element
        ElementPath p4 = new ElementPath("root", "different", "leaf");

        // reflexivity
        assertTrue(p1.equals(p1));

        // symmetry and equality for identical content
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // inequality for different content
        assertFalse(p1.equals(p3));
        assertFalse(p1.equals(p4));

        // comparison with null must be false
        assertFalse(p1.equals(null));

        // comparison with an unrelated type must be false
        assertFalse(p1.equals("some string"));

        // equal objects must have equal hash codes
        assertEquals(p1.hashCode(), p2.hashCode());
    }
}
