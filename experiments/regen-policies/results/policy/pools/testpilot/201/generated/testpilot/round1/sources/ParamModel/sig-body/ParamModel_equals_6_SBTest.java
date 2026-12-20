package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class ParamModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // Reflexive
        ParamModel p1 = new ParamModel();
        p1.setValue("alpha");
        assertTrue("Object must be equal to itself", p1.equals(p1));

        // Null comparison
        assertFalse("Object must not be equal to null", p1.equals(null));

        // Different class comparison
        assertFalse("Object must not be equal to an instance of another class", p1.equals(new Object()));

        // Equality with same value
        ParamModel p2 = new ParamModel();
        p2.setValue("alpha");
        assertTrue("Objects with identical value must be equal", p1.equals(p2));
        assertTrue("Symmetry: second object must also consider first equal", p2.equals(p1));

        // Inequality with different value
        ParamModel p3 = new ParamModel();
        p3.setValue("beta");
        assertFalse("Objects with different values must not be equal", p1.equals(p3));
        assertFalse("Symmetry for different values", p3.equals(p1));
    }
}
