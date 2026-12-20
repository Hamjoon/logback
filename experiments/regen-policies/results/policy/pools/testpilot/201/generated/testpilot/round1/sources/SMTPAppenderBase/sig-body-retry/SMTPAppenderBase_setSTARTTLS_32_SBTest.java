package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_setSTARTTLS_32_SBTest {

    @Test
    public void testSetSTARTTLS() {
        @SuppressWarnings("rawtypes")
        SMTPAppenderBase appender = new SMTPAppenderBase() {
            @Override
            protected Layout makeSubjectLayout() {
                return null; // not needed for this test
            }

            @Override
            protected Layout makeBodyLayout() {
                return null; // not needed for this test
            }

            @Override
            protected Layout makeNewToPatternLayout(String pattern) {
                return null; // not needed for this test
            }
        };

        // Default value should be false (the field is initialised to false in the source)
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // Set to true and verify
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting to true", appender.isSTARTTLS());

        // Set back to false and verify
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after setting to false", appender.isSTARTTLS());
    }
}
