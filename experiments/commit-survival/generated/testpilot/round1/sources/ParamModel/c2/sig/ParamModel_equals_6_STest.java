package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_equals_6_STest {

    @Test
    public void testEquals() {
        // two identical ParamModel instances should be equal
        ParamModel p1 = new ParamModel();
        p1.setName("myParam");
        p1.setValue("123");

        ParamModel p2 = new ParamModel();
        p2.setName("myParam");
        p2.setValue("123");

        assertTrue("Identical objects must be equal", p1.equals(p2));
        assertTrue("Equality must be symmetric", p2.equals(p1));
        assertTrue("Object must be equal to itself", p1.equals(p1));

        // comparison with null must return false
        assertFalse("Object must not be equal to null", p1.equals(null));

        // different value should make objects unequal
        ParamModel p3 = new ParamModel();
        p3.setName("myParam");
        p3.setValue("456");
        assertFalse("Objects with different values must not be equal", p1.equals(p3));

        // different name should make objects unequal
        ParamModel p4 = new ParamModel();
        p4.setName("otherParam");
        p4.setValue("123");
        assertFalse("Objects with different names must not be equal", p1.equals(p4));

        // objects of other types must not be equal
        assertFalse("Objects of different class must not be equal", p1.equals("some string"));
    }
}
