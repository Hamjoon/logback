package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setAsynchronousSending(boolean)}.
 */
public class SMTPAppenderBase_setAsynchronousSending_28_STest {

    @Test
    public void testSetAsynchronousSending() {
        // Create a real‑method mock of the abstract class so that we can invoke the
        // concrete setter/getter without having to implement the abstract methods.
        @SuppressWarnings("unchecked")
        SMTPAppenderBase<Object> appender = (SMTPAppenderBase<Object>) Mockito.mock(
                SMTPAppenderBase.class,
                Mockito.CALLS_REAL_METHODS);

        // By default the flag should be false (the default in Logback).
        assertFalse("Default asynchronousSending should be false", appender.isAsynchronousSending());

        // Turn it on and verify.
        appender.setAsynchronousSending(true);
        assertTrue("asynchronousSending should be true after setting true", appender.isAsynchronousSending());

        // Turn it off again and verify.
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should be false after setting false", appender.isAsynchronousSending());

        // Setting the same value again must leave the state unchanged.
        appender.setAsynchronousSending(false);
        assertFalse("asynchronousSending should remain false when set to false again", appender.isAsynchronousSending());
    }
}
