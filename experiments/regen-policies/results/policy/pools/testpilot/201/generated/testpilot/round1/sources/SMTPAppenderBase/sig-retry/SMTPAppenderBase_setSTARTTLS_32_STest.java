package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.pattern.PatternLayout;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.util.Properties;

/**
 * Tests for {@link SMTPAppenderBase#setSTARTTLS(boolean)}.
 */
public class SMTPAppenderBase_setSTARTTLS_32_STest {

    // Minimal concrete implementation of the abstract SMTPAppenderBase
    private static class TestSMTPAppender extends SMTPAppenderBase<Object> {

        @Override
        public String getSubject(Object event) {
            return "test-subject";
        }

        @Override
        public String getFrom() {
            return "from@example.com";
        }

        @Override
        public String getTo() {
            return "to@example.com";
        }

        /**
         * The base class requires a concrete implementation of this method.
         * For the purpose of the test a simple {@link PatternLayout} instance is sufficient.
         */
        @Override
        protected PatternLayout makeNewToPatternLayout(String pattern) {
            PatternLayout layout = new PatternLayout();
            layout.setPattern(pattern);
            layout.start();
            return layout;
        }
    }

    @Test
    public void testSetSTARTTLS() throws Exception {
        TestSMTPAppender appender = new TestSMTPAppender();

        // ---- test enabling STARTTLS ----
        appender.setSTARTTLS(true);

        // verify the private boolean field 'startTLS' is true
        Field startTLSField = SMTPAppenderBase.class.getDeclaredField("startTLS");
        startTLSField.setAccessible(true);
        assertTrue("startTLS flag should be true after setSTARTTLS(true)",
                startTLSField.getBoolean(appender));

        // verify the JavaMail property is set to "true"
        Field propsField = SMTPAppenderBase.class.getDeclaredField("javaMailProperties");
        propsField.setAccessible(true);
        Properties props = (Properties) propsField.get(appender);
        assertEquals("mail.smtp.starttls.enable should be true",
                "true", props.getProperty("mail.smtp.starttls.enable"));

        // ---- test disabling STARTTLS ----
        appender.setSTARTTLS(false);

        // verify the flag is now false
        assertFalse("startTLS flag should be false after setSTARTTLS(false)",
                startTLSField.getBoolean(appender));

        // verify the JavaMail property is set to "false"
        assertEquals("mail.smtp.starttls.enable should be false",
                "false", props.getProperty("mail.smtp.starttls.enable"));
    }
}
