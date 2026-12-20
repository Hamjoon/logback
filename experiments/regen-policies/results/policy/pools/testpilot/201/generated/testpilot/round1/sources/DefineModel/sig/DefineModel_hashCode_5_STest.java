package ch.qos.logback.core.model;

import ch.qos.logback.core.model.DefineModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class DefineModel_hashCode_5_STest {

    @Test
    public void testHashCode() {
        // Create a fresh instance of DefineModel
        DefineModel model = new DefineModel();

        // Capture the hash code multiple times
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();

        // The hash code should be consistent across multiple invocations
        assertEquals("hashCode should be consistent across calls", firstHash, secondHash);

        // The hash code should be a valid int (no exception thrown)
        // Additional sanity check: it should not be zero for a newly created object
        // (this is implementation‑dependent but serves as a lightweight sanity check)
        assertNotEquals("hashCode should not be the default zero value", 0, firstHash);
    }
}
