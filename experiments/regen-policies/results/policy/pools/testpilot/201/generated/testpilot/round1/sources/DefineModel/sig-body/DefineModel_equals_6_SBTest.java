package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // Reflexive
        DefineModel dm1 = new DefineModel();
        dm1.setScopeStr("myScope");
        assertTrue("Object should be equal to itself", dm1.equals(dm1));

        // Symmetric & same state
        DefineModel dm2 = new DefineModel();
        dm2.setScopeStr("myScope");
        assertTrue("Objects with same scopeStr should be equal (1)", dm1.equals(dm2));
        assertTrue("Objects with same scopeStr should be equal (2)", dm2.equals(dm1));

        // Different scopeStr -> not equal
        DefineModel dm3 = new DefineModel();
        dm3.setScopeStr("otherScope");
        assertFalse("Objects with different scopeStr must not be equal", dm1.equals(dm3));

        // Null comparison -> not equal
        assertFalse("Object must not be equal to null", dm1.equals(null));

        // Different class -> not equal
        assertFalse("Object must not be equal to an instance of another class", dm1.equals("someString"));
    }
}
