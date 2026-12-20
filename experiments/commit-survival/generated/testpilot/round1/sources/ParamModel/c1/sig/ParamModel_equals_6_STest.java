// Use this package and copy the imports your test needs.
package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_equals_6_STest {

    @Test
    public void testEquals() {
        // Reflexive
        ParamModel p = new ParamModel();
        p.setName("name");
        p.setValue("value");
        assertTrue(p.equals(p));

        // Symmetric – two distinct objects with same state
        ParamModel p1 = new ParamModel();
        p1.setName("name");
        p1.setValue("value");
        ParamModel p2 = new ParamModel();
        p2.setName("name");
        p2.setValue("value");
        assertTrue(p1.equals(p2));
        assertTrue(p2.equals(p1));

        // Different name – should not be equal
        ParamModel diffName = new ParamModel();
        diffName.setName("different");
        diffName.setValue("value");
        assertFalse(p1.equals(diffName));

        // Different value – should not be equal
        ParamModel diffValue = new ParamModel();
        diffValue.setName("name");
        diffValue.setValue("different");
        assertFalse(p1.equals(diffValue));

        // Comparison with null – should be false
        assertFalse(p1.equals(null));

        // Comparison with an object of another type – should be false
        assertFalse(p1.equals("some string"));
    }
}
