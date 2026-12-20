package ch.qos.logback.core.model;

import ch.qos.logback.core.model.PropertyModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class PropertyModel_equals_12_STest {

    @Test
    public void testEquals() {
        // two identical objects
        PropertyModel p1 = new PropertyModel();
        p1.setName("myProp");
        p1.setValue("myValue");

        PropertyModel p2 = new PropertyModel();
        p2.setName("myProp");
        p2.setValue("myValue");

        // reflexive
        assertTrue(p1.equals(p1));

        // symmetric & logical equality
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // different value -> not equal
        PropertyModel p3 = new PropertyModel();
        p3.setName("myProp");
        p3.setValue("otherValue");
        assertFalse(p1.equals(p3));

        // different name -> not equal
        PropertyModel p4 = new PropertyModel();
        p4.setName("otherProp");
        p4.setValue("myValue");
        assertFalse(p1.equals(p4));

        // null -> not equal
        assertFalse(p1.equals(null));

        // different class -> not equal
        assertFalse(p1.equals("some string"));
    }
}
