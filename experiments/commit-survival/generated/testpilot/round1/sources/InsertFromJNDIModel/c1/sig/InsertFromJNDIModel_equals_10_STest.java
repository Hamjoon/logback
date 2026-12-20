package ch.qos.logback.core.model;

import ch.qos.logback.core.model.InsertFromJNDIModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class InsertFromJNDIModel_equals_10_STest {

    @Test
    public void testEquals() {
        // Create two fresh instances
        InsertFromJNDIModel a = new InsertFromJNDIModel();
        InsertFromJNDIModel b = new InsertFromJNDIModel();

        // 1. Reflexivity: an object must be equal to itself
        assertTrue("Reflexive property failed", a.equals(a));

        // 2. Null comparison: must return false
        assertFalse("Comparison with null should be false", a.equals(null));

        // 3. Different class comparison: must return false
        assertFalse("Comparison with an unrelated type should be false", a.equals("some string"));

        // 4. Symmetry & consistency for two default‑constructed instances
        //    (they have the same default state, so they should be equal)
        assertTrue("Two default instances should be equal (a.equals(b))", a.equals(b));
        assertTrue("Two default instances should be equal (b.equals(a))", b.equals(a));

        // 5. Consistency of hashCode when equals is true (optional but good practice)
        //    If equals is overridden, hashCode should be consistent with it.
        //    If hashCode is not overridden, the test will still pass because the
        //    contract does not require equality of hash codes for unequal objects.
        assertEquals("Hash codes should be equal for equal objects", a.hashCode(), b.hashCode());
    }
}
