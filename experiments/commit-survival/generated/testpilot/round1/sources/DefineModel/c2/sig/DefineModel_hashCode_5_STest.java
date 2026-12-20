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

        // 2. Different objects (with default state) should normally produce different hash codes.
        // Collisions are theoretically possible but extremely unlikely for freshly created objects.
        int hashB = modelB.hashCode();
        if (firstHash == hashB) {
            // In the unlikely event of a collision, create a third instance to increase confidence.
            DefineModel modelC = new DefineModel();
            assertNotEquals("Hash codes of distinct instances should differ (collision unlikely)", firstHash, modelC.hashCode());
        } else {
            assertNotEquals("Hash codes of distinct instances should differ", firstHash, hashB);
        }
    }
}
