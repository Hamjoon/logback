package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;

public class StatusUtil_containsException_17_SBTest {

    @Test
    public void testContainsException() {
        // Arrange: create a context and add a status that carries an IllegalArgumentException
        Context context = new ContextBase();
        IllegalArgumentException iae = new IllegalArgumentException("illegal argument");
        ErrorStatus errorStatus = new ErrorStatus("something went wrong", this, iae);
        context.getStatusManager().add(errorStatus);

        // Create the utility under test
        StatusUtil statusUtil = new StatusUtil(context);

        // Act & Assert: the exact exception type should be detected
        assertTrue("Should contain IllegalArgumentException", statusUtil.containsException(IllegalArgumentException.class));

        // A superclass of the exception should also be detected (runtime exception)
        assertTrue("Should contain RuntimeException (superclass)", statusUtil.containsException(RuntimeException.class));

        // An unrelated exception type must not be reported
        assertFalse("Should not contain NullPointerException", statusUtil.containsException(NullPointerException.class));
    }
}
