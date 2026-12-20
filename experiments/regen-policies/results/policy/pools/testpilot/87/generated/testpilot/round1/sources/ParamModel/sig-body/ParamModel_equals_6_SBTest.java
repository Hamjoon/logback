package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link ParamModel#equals(Object)}.
 */
public class ParamModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // Reflexive
        ParamModel p1 = new ParamModel();
        p1.setValue("alpha");
        assertTrue("Object must be equal to itself", p1.equals(p1));

        // Symmetric & same logical state
        ParamModel p2 = new ParamModel();
        p2.setValue("alpha");
        assertTrue("Objects with same value must be equal (p1 vs p2)", p1.equals(p2));
        assertTrue("Objects with same value must be equal (p2 vs p1)", p2.equals(p1));

        // Null comparison
        assertFalse("Object must not be equal to null", p1.equals(null));

        // Different class comparison
        Object otherClass = new Object();
        assertFalse("Object must not be equal to an instance of a different class", p1.equals(otherClass));

        // Different value
        ParamModel p3 = new ParamModel();
        p3.setValue("beta");
        assertFalse("Objects with different values must not be equal", p1.equals(p3));

        // Ensure transitivity does not break (p2 vs p3)
        assertFalse("Objects with different values must not be equal (p2 vs p3)", p2.equals(p3));

        // Verify that equals respects the contract when both values are null
        ParamModel pNull1 = new ParamModel(); // value defaults to null
        ParamModel pNull2 = new ParamModel(); // value defaults to null
        assertTrue("Both values null should be considered equal", pNull1.equals(pNull2));
        assertTrue("Equality must be symmetric for null values", pNull2.equals(pNull1));
    }
}
