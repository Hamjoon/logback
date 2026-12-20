package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSmtpPort_18_SBTest {

    /**
     * A minimal concrete implementation of {@link SMTPAppenderBase} that
     * implements the required abstract method and exposes the private
     * {@code smtpPort} field via reflection.
     */
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        protected void append(Object eventObject) {
            // No‑op: we only need the class to be concrete for instantiation.
        }

        /**
         * {@link SMTPAppenderBase} declares {@code makeNewToPatternLayout} as
         * abstract. For the purpose of this test a simple {@link PatternLayout}
         * implementation is sufficient.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.setContext(getContext());
            layout.start();
            return layout;
        }

        /**
         * Retrieves the current value of the private {@code smtpPort} field
         * using reflection.
         */
        public int getSmtpPort() {
            try {
                Field f = SMTPAppenderBase.class.getDeclaredField("smtpPort");
                f.setAccessible(true);
                return (int) f.get(this);
            } catch (Exception e) {
                throw new RuntimeException("Unable to access smtpPort field", e);
            }
        }
    }

    @Test
    public void testSetSmtpPort() {
        TestSMTPAppender appender = new TestSMTPAppender();

        // Verify the default port (Logback defaults to 25)
        assertEquals(25, appender.getSmtpPort());

        // Change the port and verify the setter updates the field.
        int newPort = 587;
        appender.setSmtpPort(newPort);
        assertEquals(newPort, appender.getSmtpPort());

        // Another arbitrary value to ensure repeated calls work.
        int anotherPort = 2525;
        appender.setSmtpPort(anotherPort);
        assertEquals(anotherPort, appender.getSmtpPort());
    }
}
