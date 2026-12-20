package ch.qos.logback.core.status;

import ch.qos.logback.core.status.StatusUtil;
import ch.qos.logback.core.status.ErrorStatus;
import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;

public class StatusUtil_containsException_17_STest {

    @Test
    public void testContainsException() {
        // Build a throwable chain: IllegalArgumentException -> NullPointerException
        NullPointerException cause = new NullPointerException("null cause");
        IllegalArgumentException top = new IllegalArgumentException("top exception", cause);

        // Create a Status that carries the throwable chain
        ErrorStatus status = new ErrorStatus("error message", null, top);

        // The utility should detect both exception types present in the chain
        assertTrue(StatusUtil.containsException(IllegalArgumentException.class, status));
        assertTrue(StatusUtil.containsException(NullPointerException.class, status));

        // It must return false for an exception type that is not in the chain
        assertFalse(StatusUtil.containsException(IOException.class, status));
    }
}
