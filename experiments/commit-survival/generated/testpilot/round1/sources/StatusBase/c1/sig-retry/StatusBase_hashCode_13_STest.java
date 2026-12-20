package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hashCode_13_STest {

    @Test
    public void testHashCode() {
        // common data for the two equal objects
        Throwable throwable = new RuntimeException("same cause");
        Object origin = new Object();

        // Create first concrete StatusBase instance (ErrorStatus) and configure it
        StatusBase s1 = new ErrorStatus("same message", origin, throwable);

        // Create second concrete StatusBase instance with identical state
        StatusBase s2 = new ErrorStatus("same message", origin, throwable);

        // The hash codes must be equal because the objects are logically identical
        assertEquals("Hash codes should be equal for identical state", s1.hashCode(), s2.hashCode());

        // Create a third instance that differs in the message field
        StatusBase s3 = new ErrorStatus("different message", origin, throwable);

        // Verify that the hash code differs after the state change
        assertNotEquals("Hash codes should differ after state change", s1.hashCode(), s3.hashCode());
    }
}
