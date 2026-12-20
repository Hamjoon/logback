package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_hashCode_5_SBTest {

    @Test
    public void testHashCode() {
        // Create two instances with identical state using the available constructor
        DefineModel dm1 = new DefineModel("testName", "testValue", "local");
        DefineModel dm2 = new DefineModel("testName", "testValue", "local");

        // Their hashCodes must be equal
        assertEquals(dm1.hashCode(), dm2.hashCode());

        // Changing the scope should change the hashCode – create a new instance with a different scope
        DefineModel dm3 = new DefineModel("testName", "testValue", "context");
        assertNotEquals(dm1.hashCode(), dm3.hashCode());

        // hashCode must be consistent across multiple invocations
        int first = dm1.hashCode();
        assertEquals(first, dm1.hashCode());
    }
}
