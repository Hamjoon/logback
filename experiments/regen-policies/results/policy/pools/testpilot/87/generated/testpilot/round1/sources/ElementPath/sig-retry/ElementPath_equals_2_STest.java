package ch.qos.logback.core.joran.spi;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import static org.junit.Assert.*;

public class ElementPath_equals_2_STest {

    @Test
    public void testEquals() {
        // two paths with identical element sequences
        List<String> list1 = Arrays.asList("root", "child", "leaf");
        ElementPath p1 = new ElementPath(list1);
        ElementPath p2 = new ElementPath(list1);

        // a path that is a prefix of p1
        List<String> list3 = Arrays.asList("root", "child");
        ElementPath p3 = new ElementPath(list3);

        // a path that differs in the middle element
        List<String> list4 = Arrays.asList("root", "different", "leaf");
        ElementPath p4 = new ElementPath(list4);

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
