package ch.qos.logback.core.status;

import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_SBTest {

    /**
     * Simple concrete subclass that exposes the protected constructors of {@link StatusBase}.
     */
    private static class TestStatus extends StatusBase {
        TestStatus(int level, String message, Object origin) {
            super(level, message, origin);
        }

        TestStatus(int level, String message, Object origin, Throwable t) {
            super(level, message, origin, t);
        }
    }

    @Test
    public void testGetMessage() {
        // Instance without a message should return null
        StatusBase emptyStatus = new TestStatus(0, null, null);
        assertNull("Message should be null when not set", emptyStatus.getMessage());

        // Instance with a message set via the constructor should return that message
        String expected = "expected message";
        StatusBase messageStatus = new TestStatus(0, expected, null);
        assertEquals("Message should match the value set via constructor", expected,
                messageStatus.getMessage());

        // Another instance created with a constructor that sets the message should also return it
        StatusBase ctorStatus = new TestStatus(0, "ctor message", null);
        assertEquals("ctor message", ctorStatus.getMessage());
    }
}
