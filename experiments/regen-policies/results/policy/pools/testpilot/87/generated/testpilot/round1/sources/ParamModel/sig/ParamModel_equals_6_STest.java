package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_equals_6_STest {

    @Test
    public void testEquals() {
        // two identical objects
        ParamModel p1 = new ParamModel();
        p1.setName("foo");
        p1.setValue("bar");

        ParamModel p2 = new ParamModel();
        p2.setName("foo");
        p2.setValue("bar");

        // reflexive
        assertTrue(p1.equals(p1));

        // symmetric and logical equality
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // transitive (using a third identical instance)
        ParamModel p3 = new ParamModel();
        p3.setName("foo");
        p3.setValue("bar");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p3));
        assertTrue(p1.equals(p3));

        // different value
        ParamModel pDiffValue = new ParamModel();
        pDiffValue.setName("foo");
        pDiffValue.setValue("baz");
        assertFalse(p1.equals(pDiffValue));

        // different name
        ParamModel pDiffName = new ParamModel();
        pDiffName.setName("different");
        pDiffName.setValue("bar");
        assertFalse(p1.equals(pDiffName));

        // null comparison
        assertFalse(p1.equals(null));

        // comparison with unrelated type
        assertFalse(p1.equals("some string"));
    }
}
