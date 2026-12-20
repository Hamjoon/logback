package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_equals_6_SBTest {

    @Test
    public void testEquals() {
        // reflexive
        DefineModel dm1 = new DefineModel();
        dm1.setScopeStr("myScope");
        assertTrue("Object should be equal to itself", dm1.equals(dm1));

        // symmetric & same content
        DefineModel dm2 = new DefineModel();
        dm2.setScopeStr("myScope");
        assertTrue("Objects with same scopeStr should be equal (1)", dm1.equals(dm2));
        assertTrue("Objects with same scopeStr should be equal (2)", dm2.equals(dm1));

        // null comparison
        assertFalse("Object should not be equal to null", dm1.equals(null));

        // different class comparison
        assertFalse("Object should not be equal to an instance of another class", dm1.equals(new Object()));

        // different scopeStr
        DefineModel dm3 = new DefineModel();
        dm3.setScopeStr("otherScope");
        assertFalse("Objects with different scopeStr should not be equal", dm1.equals(dm3));

        // ensure super.equals is also respected (if Model has a name field)
        // Assuming Model has a setName method; if not, this block will simply be a no‑op.
        try {
            dm1.getClass().getMethod("setName", String.class).invoke(dm1, "name1");
            dm2.getClass().getMethod("setName", String.class).invoke(dm2, "name2");
            // now dm1 and dm2 differ in the super class state, equals should be false
            assertFalse("Objects differing in super class state should not be equal", dm1.equals(dm2));
        } catch (NoSuchMethodException ignored) {
            // Model does not expose a name setter; nothing to test here.
        } catch (Exception e) {
            fail("Unexpected exception while testing super.equals behavior: " + e);
        }
    }
}
