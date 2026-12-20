package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_equals_12_STest {

    @Test
    public void testEquals() {
        // two identical Status objects should be equal
        StatusBase s1 = new StatusBase(1, "test-message", null) {};
        StatusBase s2 = new StatusBase(1, "test-message", null) {};
        assertTrue(s1.equals(s2));
        assertTrue(s2.equals(s1));

        // different level -> not equal
        StatusBase sDiffLevel = new StatusBase(2, "test-message", null) {};
        assertFalse(s1.equals(sDiffLevel));

        // different message -> not equal
        StatusBase sDiffMsg = new StatusBase(1, "other-message", null) {};
        assertFalse(s1.equals(sDiffMsg));

        // compare with null -> not equal
        assertFalse(s1.equals(null));

        // compare with an unrelated type -> not equal
        assertFalse(s1.equals("some string"));
    }
}
