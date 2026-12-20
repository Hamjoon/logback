package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsException_17_SBTest {

    @Test
    public void testContainsException() {
        // Arrange: create a StatusUtil and add a status that carries an IllegalArgumentException
        StatusUtil statusUtil = new StatusUtil();
        IllegalArgumentException iae = new IllegalArgumentException("illegal argument");
        statusUtil.add(new ErrorStatus("test error", null, iae));

        // Act & Assert: the exact exception type should be reported as present
        assertTrue("Should contain IllegalArgumentException", statusUtil.containsException(IllegalArgumentException.class));

        // Act & Assert: a different exception type that was not added should not be reported
        assertFalse("Should not contain NullPointerException", statusUtil.containsException(NullPointerException.class));

        // Act & Assert: a superclass of the added exception should also be reported
        assertTrue("Should contain RuntimeException (superclass of IllegalArgumentException)",
                statusUtil.containsException(RuntimeException.class));
    }
}
