package ch.qos.logback.core.status;

import ch.qos.logback.core.status.BasicStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_equals_12_STest {

    @Test
    public void testEquals() {
        // two identical Status objects should be equal
        BasicStatus s1 = new BasicStatus(1, "test-message", null);
        BasicStatus s2 = new BasicStatus(1, "test-message", null);
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));

        // different level -> not equal
        BasicStatus sDiffLevel = new BasicStatus(2, "test-message", null);
        assertFalse(s1.equals(sDiffLevel));

        // different message -> not equal
        BasicStatus sDiffMsg = new BasicStatus(1, "other-message", null);
        assertFalse(s1.equals(sDiffMsg));

        // compare with null -> not equal
        assertFalse(s1.equals(null));

        // compare with an unrelated type -> not equal
        assertFalse(s1.equals("some string"));
    }
}
