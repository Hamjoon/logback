package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#isAsynchronousSending()}.
 */
public class SMTPAppenderBase_isAsynchronousSending_27_SBTest {

    @Test
    public void testIsAsynchronousSending() {
        // Create a real‑method mock of the abstract class so that we can call its concrete methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the flag should be false (the default value in the class).
        assertFalse("Default asynchronousSending should be false", appender.isAsynchronousSending());

        // Set the flag to true and verify the getter reflects the change.
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setter", appender.isAsynchronousSending());

        // Set the flag back to false and verify again.
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after resetting", appender.isAsynchronousSending());
    }
}
