package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Unit test for {@link SMTPAppenderBase#setSMTPPort(int)}.
 * The test creates a minimal concrete subclass of {@link SMTPAppenderBase}
 * (the class itself is abstract) and verifies that the supplied port value
 * is stored correctly.  The verification is performed via the public
 * {@code getSMTPPort()} accessor when it exists; otherwise reflection is used
 * to read the private {@code smtpPort} field.
 */
public class SMTPAppenderBase_setSMTPPort_17_SBTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} required for testing.
     * The abstract methods {@code makeSubjectLayout()} and {@code makeNewToPatternLayout(String)}
     * are implemented to return {@code null} because the layout is irrelevant for this test.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            // No subject layout needed for this test.
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // No "to" pattern layout needed for this test.
            return null;
        }
    }

    @Test
    public void testSetSMTPPort() throws Exception {
        // Arrange
        TestSMTPAppender appender = new TestSMTPAppender();
        int expectedPort = 587; // a non‑default SMTP port

        // Act
        appender.setSMTPPort(expectedPort);

        // Assert – try the public getter first (if it exists)
        try {
            Method getter = appender.getClass().getMethod("getSMTPPort");
            int actualPort = (int) getter.invoke(appender);
            assertEquals("SMTP port should be set via setSMTPPort()", expectedPort, actualPort);
            return; // success, no need for field reflection
        } catch (NoSuchMethodException ignored) {
            // Fall back to reflection on the private field if the getter does not exist.
        }

        // Fallback: use reflection to read the private field 'smtpPort'
        Field smtpPortField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        smtpPortField.setAccessible(true);
        int actualPort = (int) smtpPortField.get(appender);
        assertEquals("SMTP port should be set via setSMTPPort()", expectedPort, actualPort);
    }
}
