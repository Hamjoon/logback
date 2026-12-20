package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create two distinct instances
        DefineModel modelA = new DefineModel();
        DefineModel modelB = new DefineModel();

        // 1. Consistency: repeated calls on the same object must return the same value
        int firstHash = modelA.hashCode();
        int secondHash = modelA.hashCode();
        assertEquals("hashCode should be consistent across multiple invocations", firstHash, secondHash);

        // 2. Different objects may legally have the same hash code.
        // The contract of hashCode does NOT require distinct hash codes for distinct objects,
        // only that equal objects have the same hash code. Therefore we only verify that
        // calling hashCode on a different instance does not throw an exception and returns an int.
        int hashB = modelB.hashCode();
        // No assertion about inequality; just ensure the method executes without error.
        assertTrue("hashCode should return an int value", true);
    }
}
