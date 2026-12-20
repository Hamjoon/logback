package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSMTPHost(String)}.
 */
public class SMTPAppenderBase_setSMTPHost_13_SDTest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it for testing. All abstract methods return {@code null} because
     * they are not needed for the {@code setSMTPHost} behaviour.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {
        @Override
        protected Layout<Object> makeSubjectLayout() {
            return null;
        }

        @Override
        protected Layout<Object> makeBodyLayout() {
            return null;
        }

        @Override
        protected EventEvaluator<Object> makeEvaluator() {
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            return null;
        }
    }

    @Test
    public void testSetSMTPHost() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Access the private field that stores the host name.
        Field hostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        hostField.setAccessible(true);

        // Initially the host should be null.
        assertNull("SMTP host should be null before any setter call", hostField.get(appender));

        // Set a non‑null host and verify the field is updated.
        String expectedHost = "mail.example.com";
        appender.setSMTPHost(expectedHost);
        assertEquals("SMTP host should be set to the value passed to setSMTPHost",
                expectedHost, hostField.get(appender));

        // Setting the host to null should clear the field.
        appender.setSMTPHost(null);
        assertNull("SMTP host should be null after setting null", hostField.get(appender));
    }
}
