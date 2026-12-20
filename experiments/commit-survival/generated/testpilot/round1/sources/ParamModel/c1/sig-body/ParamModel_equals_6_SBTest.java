package ch.qos.logback.core.model;

import ch.qos.logback.core.model.ParamModel;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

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
        assertFalse("Object must not be equal to an instance of another class", p1.equals("some string"));

        // Equality with same value
        ParamModel p2 = new ParamModel();
        p2.setValue("alpha");
        assertTrue("Objects with identical values must be equal", p1.equals(p2));
        assertTrue("Symmetry: second object must also consider first equal", p2.equals(p1));

        // Inequality with different value
        ParamModel p3 = new ParamModel();
        p3.setValue("beta");
        assertFalse("Objects with different values must not be equal", p1.equals(p3));
        assertFalse("Symmetry for different values", p3.equals(p1));

        // Both values null – should be equal
        ParamModel p4 = new ParamModel(); // value defaults to null
        ParamModel p5 = new ParamModel(); // value defaults to null
        assertTrue("Objects with both values null must be equal", p4.equals(p5));
        assertTrue("Symmetry for null values", p5.equals(p4));
    }
}
