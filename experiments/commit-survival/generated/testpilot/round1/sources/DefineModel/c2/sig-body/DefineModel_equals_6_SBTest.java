package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // Create two fresh instances
        DefineModel dm1 = new DefineModel();
        DefineModel dm2 = new DefineModel();

        // Reflexivity
        assertTrue("An object must be equal to itself", dm1.equals(dm1));

        // Null comparison
        assertFalse("An object must not be equal to null", dm1.equals(null));

        // Different class comparison
        assertFalse("An object must not be equal to an instance of another class", dm1.equals("some string"));

        // Both have default (null) scopeStr – should be equal because Objects.equals(null, null) is true
        assertTrue("Two DefineModel instances with null scopeStr should be equal", dm1.equals(dm2));

        // Set scopeStr on the first instance only – now they differ
        dm1.setScopeStr("foo");
        assertFalse("Instances with different scopeStr values must not be equal", dm1.equals(dm2));

        // Set the same scopeStr on the second instance – now they should be equal again
        dm2.setScopeStr("foo");
        assertTrue("Instances with identical scopeStr values must be equal", dm1.equals(dm2));

        // Change scopeStr on the second instance – inequality again
        dm2.setScopeStr("bar");
        assertFalse("Changing scopeStr should affect equality", dm1.equals(dm2));
    }
}
