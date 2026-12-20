package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link SMTPAppenderBase#setSessionViaJNDI(boolean)}.
 */
public class SMTPAppenderBase_setSessionViaJNDI_44_STest {

    /**
     * Verifies that {@code setSessionViaJNDI} correctly updates the internal
     * {@code sessionViaJNDI} flag. The flag is exposed via the {@code isSessionViaJNDI()}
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
     *
     * Note: The class uses the raw type of {@link SMTPAppenderBase} to avoid the
     * dependency on {@code ch.qos.logback.classic.spi.ILoggingEvent}, which is not
     * present on the classpath for this test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase {

        @Override
        protected Layout makeSubjectLayout() {
            // Return a mock Layout – its behaviour is irrelevant for this test.
            return Mockito.mock(Layout.class);
        }

        @Override
        protected Layout makeMessageLayout() {
            return Mockito.mock(Layout.class);
        }

        @Override
        protected Layout makeNewToPatternLayout(String pattern) {
            // The pattern is not used in this test; return a mock.
            return Mockito.mock(Layout.class);
        }
    }
}
