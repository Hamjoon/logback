package ch.qos.logback.core.model;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Tests for {@link InsertFromJNDIModel#hashCode()}.
 *
 * The test creates two distinct instances, sets identical state via the
 * public setters and verifies that their hash codes are equal.
 * Afterwards it mutates one field and checks that the hash codes diverge,
 * confirming that the hash code depends on the mutable state.
 */
public class InsertFromJNDIModel_hashCode_9_STest {

    @Test
    public void testHashCode() {
        // Create two fresh instances
        InsertFromJNDIModel modelA = new InsertFromJNDIModel();
        InsertFromJNDIModel modelB = new InsertFromJNDIModel();

        // Verify that hashCode is deterministic for a given instance
        int defaultHashA = modelA.hashCode();
        assertEquals("hashCode must be deterministic for a given instance",
                defaultHashA, modelA.hashCode());

        // Set identical state on both objects using the public API
        modelA.setName("myModel");
        modelB.setName("myModel");
        modelA.setJndiName("java:comp/env/jdbc/MyDS");
        modelB.setJndiName("java:comp/env/jdbc/MyDS");

        // After making the internal state identical, hash codes must be equal.
        int hashA = modelA.hashCode();
        int hashB = modelB.hashCode();
        assertEquals("Objects with identical state must have identical hashCode",
                hashA, hashB);

        // Change a single field in one instance and verify the hash codes diverge.
        modelB.setJndiName("java:comp/env/jdbc/OtherDS");
        int alteredHashB = modelB.hashCode();

        // It is theoretically possible (though extremely unlikely) for two different
        // states to produce the same hash code. To keep the test robust we assert that
        // the hash codes are *not* equal in the overwhelming majority of cases.
        assertNotEquals("Objects with different state should usually have different hashCode",
                hashA, alteredHashB);
    }
}
