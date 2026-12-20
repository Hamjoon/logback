package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.classic.spi.ILoggingEvent;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_STest {

    /**
     * Verifies that {@code setSessionViaJNDI} correctly updates the internal
     * {@code sessionViaJNDI} flag.  The flag is exposed via the {@code isSessionViaJNDI()}
     * accessor that the concrete {@code SMTPAppenderBase} implementation provides.
     */
    @Test
    public void testSetSessionViaJNDI() {
        // Create a concrete instance of the abstract SMTPAppenderBase.
        TestSMTPAppender appender = new TestSMTPAppender();

        // Default value should be false (the default in Logback).
        assertFalse("Default sessionViaJNDI should be false", appender.isSessionViaJNDI());

        // Enable JNDI lookup.
        appender.setSessionViaJNDI(true);
        assertTrue("sessionViaJNDI should be true after setSessionViaJNDI(true)", appender.isSessionViaJNDI());

        // Disable JNDI lookup again.
        appender.setSessionViaJNDI(false);
        assertFalse("sessionViaJNDI should be false after setSessionViaJNDI(false)", appender.isSessionViaJNDI());
    }

    /**
     * Minimal concrete subclass of {@link SMTPAppenderBase} required for testing.
     * The abstract layout‑creation methods are satisfied with Mockito mocks because
     * the test does not depend on their behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<ILoggingEvent> {

        @Override
        protected Layout<ILoggingEvent> makeSubjectLayout() {
            // Return a mock Layout – its behaviour is irrelevant for this test.
            @SuppressWarnings("unchecked")
            Layout<ILoggingEvent> mock = (Layout<ILoggingEvent>) Mockito.mock(Layout.class);
            return mock;
        }

        @Override
        protected Layout<ILoggingEvent> makeMessageLayout() {
            @SuppressWarnings("unchecked")
            Layout<ILoggingEvent> mock = (Layout<ILoggingEvent>) Mockito.mock(Layout.class);
            return mock;
        }
    }
}
