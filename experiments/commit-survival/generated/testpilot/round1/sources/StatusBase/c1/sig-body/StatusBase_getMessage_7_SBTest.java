package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusBase;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusBase_getMessage_7_SBTest {

    @Test
    public void testGetMessage() {
        // Instance without a message should return null
        StatusBase emptyStatus = new StatusBase() {};
        assertNull("Message should be null when not set", emptyStatus.getMessage());

        // Instance with a message set via the setter should return that message
        StatusBase messageStatus = new StatusBase() {};
        String expected = "expected message";
        messageStatus.setMessage(expected);
        assertEquals("Message should match the value set via setMessage()", expected,
                messageStatus.getMessage());

        // Instance created with a constructor that sets the message should also return it
        StatusBase ctorStatus = new StatusBase() {
            {
                // Using the protected constructor of StatusBase via an instance initializer
                // level = 0 (INFO), message = "ctor message", throwable = null
                setLevel(0);
                setMessage("ctor message");
                setThrowable(null);
            }
        };
        assertEquals("ctor message", ctorStatus.getMessage());
    }
}
