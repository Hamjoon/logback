package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // reflexive
        ParamModel p1 = new ParamModel();
        p1.setName("myParam");
        p1.setValue("123");
        assertTrue(p1.equals(p1));

        // symmetric & same content
        ParamModel p2 = new ParamModel();
        p2.setName("myParam");
        p2.setValue("123");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // null comparison
        assertFalse(p1.equals(null));

        // different class
        assertFalse(p1.equals("not a ParamModel"));

        // different value (same name)
        ParamModel p3 = new ParamModel();
        p3.setName("myParam");
        p3.setValue("456");
        assertFalse(p1.equals(p3));

        // different name (same value) – super.equals should fail
        ParamModel p4 = new ParamModel();
        p4.setName("otherParam");
        p4.setValue("123");
        assertFalse(p1.equals(p4));
    }
}
