package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setAsynchronousSending(boolean)}.
 */
public class SMTPAppenderBase_setAsynchronousSending_28_SBTest {

    @Test
    public void testSetAsynchronousSending() {
        // Create a mock of the abstract class that calls real methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the flag should be false (the default value in the class).
        assertFalse("Default asynchronousSending should be false", appender.isAsynchronousSending());

        // Set to true and verify.
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setting true", appender.isAsynchronousSending());

        // Set back to false and verify.
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setting false", appender.isAsynchronousSending());
    }
}
