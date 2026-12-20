package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create first instance and set its properties directly (DefineModel exposes public fields)
        DefineModel modelA = new DefineModel();
        modelA.name = "myVar";
        modelA.value = "123";
        modelA.scope = "local";

        // Create second instance with identical property values
        DefineModel modelB = new DefineModel();
        modelB.name = "myVar";
        modelB.value = "123";
        modelB.scope = "local";

        // Hash codes must be equal for objects that are equal in state
        assertEquals("Hash codes should match for identical models",
                modelA.hashCode(), modelB.hashCode());

        // Consistency: multiple invocations should return the same value
        int firstCall = modelA.hashCode();
        int secondCall = modelA.hashCode();
        assertEquals("Hash code should be consistent across calls", firstCall, secondCall);

        // Change a property and verify that the hash code changes
        modelB.value = "456";
        assertNotEquals("Hash code should differ when state changes",
                modelA.hashCode(), modelB.hashCode());
    }
}
