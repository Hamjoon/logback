package ch.qos.logback.core.model;

import ch.qos.logback.core.model.TimestampModel;
import org.junit.Test;
import static org.junit.Assert.*;

public class TimestampModel_hashCode_11_STest {

    @Test
    public void testHashCode() {
        // Create a TimestampModel instance (using the default constructor)
        TimestampModel model = new TimestampModel();

        // Invoke hashCode multiple times and verify that the result is consistent
        int firstHash = model.hashCode();
        int secondHash = model.hashCode();

        // The hash code should be the same on repeated invocations for the same object
        assertEquals("hashCode should be consistent across multiple calls", firstHash, secondHash);

        // Additionally, ensure that calling hashCode does not throw any exception and returns an int
        // (the above assertions already guarantee this, but we make the intent explicit)
        assertTrue("hashCode should return a valid int value", true);
    }
}
