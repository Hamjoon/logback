package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Create two instances with identical state
        DefineModel dm1 = new DefineModel();
        dm1.setName("testName");
        dm1.setValue("testValue");
        dm1.setScope("local");

        DefineModel dm2 = new DefineModel();
        dm2.setName("testName");
        dm2.setValue("testValue");
        dm2.setScope("local");

        // Their hashCodes must be equal
        assertEquals(dm1.hashCode(), dm2.hashCode());

        // Changing the scope should change the hashCode
        dm2.setScope("context");
        assertNotEquals(dm1.hashCode(), dm2.hashCode());

        // hashCode must be consistent across multiple invocations
        int first = dm1.hashCode();
        assertEquals(first, dm1.hashCode());
    }
}
