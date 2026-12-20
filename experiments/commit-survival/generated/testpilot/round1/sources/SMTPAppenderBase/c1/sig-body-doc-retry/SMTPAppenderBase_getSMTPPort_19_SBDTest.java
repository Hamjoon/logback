package ch.qos.logback.core.net;

import org.junit.Test;
import static org.junit.Assert.*;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.pattern.PatternLayoutBase;

/**
 * Fixed test for {@link SMTPAppenderBase#getSMTPPort()}.
 * <p>
 * The original test failed because {@link SMTPAppenderBase} is abstract and
 * requires implementations of several abstract methods.  The minimal concrete
 * subclass below provides no‑op implementations of those methods – they are
 * not needed for the port‑related test.
 */
public class SMTPAppenderBase_getSMTPPort_19_SBDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: this test does not need to actually log anything.
        }

        // -----------------------------------------------------------------
        // The following three methods are abstract in SMTPAppenderBase.
        // They are not used by the test, so we provide simple stub
        // implementations that satisfy the compiler.
        // -----------------------------------------------------------------

        @Override
        protected Layout<Object> makeLayout() {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        protected PatternLayoutBase<Object> makeSubjectLayout() {
            // Not needed for this test – return null.
            return null;
        }

        @Override
        protected PatternLayoutBase<Object> makeNewToPatternLayout(String toPattern) {
            // Not needed for this test – return null.
            return null;
        }
    }

    @Test
    public void testGetSMTPPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default SMTP port (as defined by Logback, typically 25)
        int defaultPort = appender.getSMTPPort();
        assertEquals("Default SMTP port should be 25", 25, defaultPort);

        // Change the port using the public setter and verify the getter reflects the change
        int newPort = 587;
        appender.setSMTPPort(newPort);
        assertEquals("SMTP port should reflect the value set via setSMTPPort", newPort, appender.getSMTPPort());
    }
}
