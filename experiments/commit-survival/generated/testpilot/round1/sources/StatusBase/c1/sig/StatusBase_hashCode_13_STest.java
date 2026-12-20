package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_hashCode_13_STest {

    @Test
    public void testHashCode() {
        // Create first StatusBase instance and configure it
        StatusBase s1 = new StatusBase();
        s1.setLevel(Status.ERROR);
        s1.setMessage("same message");
        Throwable throwable = new RuntimeException("same cause");
        s1.setThrowable(throwable);
        Object origin = new Object();
        s1.setOrigin(origin);

        // Create second StatusBase instance with identical state
        StatusBase s2 = new StatusBase();
        s2.setLevel(Status.ERROR);
        s2.setMessage("same message");
        s2.setThrowable(throwable);
        s2.setOrigin(origin);

        // The hash codes must be equal because the objects are logically identical
        assertEquals("Hash codes should be equal for identical state", s1.hashCode(), s2.hashCode());

        // Change a field in the second instance and verify that the hash code changes
        s2.setMessage("different message");
        assertNotEquals("Hash codes should differ after state change", s1.hashCode(), s2.hashCode());
    }
}
