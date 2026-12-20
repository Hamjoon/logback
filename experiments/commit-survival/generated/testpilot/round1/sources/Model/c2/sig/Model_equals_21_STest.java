package ch.qos.logback.core.model;

import ch.qos.logback.core.model.Model;
import org.junit.Test;
import static org.junit.Assert.*;

public class Model_equals_21_STest {

    @Test
    public void testEquals() {
        // create two instances that should be equal according to the contract
        Model m1 = new Model();
        Model m2 = new Model();

        // reflexive: an object must be equal to itself
        assertTrue("Reflexive test failed", m1.equals(m1));

        // symmetric: if m1 equals m2 then m2 must equal m1
        assertTrue("Symmetric test (m1 vs m2) failed", m1.equals(m2));
        assertTrue("Symmetric test (m2 vs m1) failed", m2.equals(m1));

        // consistency with hashCode: equal objects must have the same hash code
        assertEquals("Hash code consistency failed", m1.hashCode(), m2.hashCode());

        // null comparison: any non‑null object must not be equal to null
        assertFalse("Null comparison failed", m1.equals(null));

        // different type comparison: must return false
        assertFalse("Different type comparison failed", m1.equals("some string"));
    }
}
