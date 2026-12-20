package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Test for {@link SMTPAppenderBase#setSMTPPort(int)}.
 */
public class SMTPAppenderBase_setSMTPPort_17_STest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it and exercise the {@code setSMTPPort} method.
     */
    private static class MinimalSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected Layout<Object> makeSubjectLayout() {
            // No subject layout needed for this test.
            return null;
        }

        @Override
        protected Layout<Object> makeNewToPatternLayout(String pattern) {
            // No pattern layout needed for this test.
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No actual appending required for this test.
        }
    }

    @Test
    public void testSetSMTPPort() throws Exception {
        MinimalSMTPAppender appender = new MinimalSMTPAppender();

        // default value (as defined in the source) is 25; we verify that we can change it
        int newPort = 587;
        appender.setSMTPPort(newPort);

        // Use reflection to read the (protected) smtpPort field
        Field smtpPortField = SMTPAppenderBase.class.getDeclaredField("smtpPort");
        smtpPortField.setAccessible(true);
        int actualPort = (int) smtpPortField.get(appender);

        assertEquals("SMTP port should be updated by setSMTPPort()", newPort, actualPort);
    }
}
