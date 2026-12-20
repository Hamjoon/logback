package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create first instance and set its properties
        DefineModel modelA = new DefineModel();
        modelA.setName("myVar");
        modelA.setValue("123");
        modelA.setScope("local");

        // Create second instance with identical property values
        DefineModel modelB = new DefineModel();
        modelB.setName("myVar");
        modelB.setValue("123");
        modelB.setScope("local");

        // Hash codes must be equal for objects that are equal in state
        assertEquals("Hash codes should match for identical models", modelA.hashCode(), modelB.hashCode());

        // Consistency: multiple invocations should return the same value
        int firstCall = modelA.hashCode();
        int secondCall = modelA.hashCode();
        assertEquals("Hash code should be consistent across calls", firstCall, secondCall);

        // Change a property and verify that the hash code changes
        modelB.setValue("456");
        assertNotEquals("Hash code should differ when state changes", modelA.hashCode(), modelB.hashCode());
    }
}
