package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

public class DefineModel_equals_6_SBTest {

    @Test
    public void testEquals() throws Exception {
        // create first instance and set its scopeStr to "local"
        DefineModel dm1 = new DefineModel();
        Field f1 = DefineModel.class.getDeclaredField("scopeStr");
        f1.setAccessible(true);
        f1.set(dm1, "local");

        // create second instance with the same scopeStr
        DefineModel dm2 = new DefineModel();
        Field f2 = DefineModel.class.getDeclaredField("scopeStr");
        f2.setAccessible(true);
        f2.set(dm2, "local");

        // create third instance with a different scopeStr
        DefineModel dm3 = new DefineModel();
        Field f3 = DefineModel.class.getDeclaredField("scopeStr");
        f3.setAccessible(true);
        f3.set(dm3, "global");

        // reflexive
        assertTrue("Object must be equal to itself", dm1.equals(dm1));

        // symmetric with same state
        assertTrue("Objects with same scopeStr should be equal", dm1.equals(dm2));
        assertTrue("Symmetry: second object should equal first", dm2.equals(dm1));

        // transitive not needed for a single test method, but we can check consistency
        assertTrue("Equality must be consistent", dm1.equals(dm2) && dm2.equals(dm1));

        // null comparison
        assertFalse("Object must not be equal to null", dm1.equals(null));

        // different class comparison
        assertFalse("Object must not be equal to an instance of another class", dm1.equals("some string"));

        // different internal state
        assertFalse("Objects with different scopeStr should not be equal", dm1.equals(dm3));
    }
}
