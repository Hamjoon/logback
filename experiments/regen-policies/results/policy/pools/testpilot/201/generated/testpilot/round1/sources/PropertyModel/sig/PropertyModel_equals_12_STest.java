package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_equals_12_STest {

    @Test
    public void testEquals() {
        // create two identical PropertyModel instances
        PropertyModel p1 = new PropertyModel();
        p1.setName("myName");
        p1.setValue("myValue");

        PropertyModel p2 = new PropertyModel();
        p2.setName("myName");
        p2.setValue("myValue");

        // create a different PropertyModel instance
        PropertyModel p3 = new PropertyModel();
        p3.setName("myName");
        p3.setValue("otherValue");

        // reflexive
        assertTrue(p1.equals(p1));

        // symmetric
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // inequality with different value
        assertFalse(p1.equals(p3));

        // inequality with null
        assertFalse(p1.equals(null));

        // inequality with an object of another type
        assertFalse(p1.equals("not a PropertyModel"));
    }
}
