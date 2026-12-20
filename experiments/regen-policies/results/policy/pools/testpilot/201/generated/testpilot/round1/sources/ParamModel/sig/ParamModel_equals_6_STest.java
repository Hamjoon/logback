package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_equals_6_STest {

    @Test
    public void testEquals() {
        // create a reference object
        ParamModel p1 = new ParamModel();
        p1.setName("foo");
        p1.setValue("bar");

        // same instance – should be true (reflexive)
        assertTrue(p1.equals(p1));

        // different instance with same state – should be true
        ParamModel p2 = new ParamModel();
        p2.setName("foo");
        p2.setValue("bar");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1)); // symmetry

        // different value – should be false
        ParamModel p3 = new ParamModel();
        p3.setName("foo");
        p3.setValue("baz");
        assertFalse(p1.equals(p3));

        // different name – should be false
        ParamModel p4 = new ParamModel();
        p4.setName("different");
        p4.setValue("bar");
        assertFalse(p1.equals(p4));

        // null – should be false
        assertFalse(p1.equals(null));

        // object of another type – should be false
        assertFalse(p1.equals("some string"));
    }
}
