package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;
import static org.junit.Assert.*;

public class SMTPAppenderBase_isSTARTTLS_31_STest {

    @Test
    public void testIsSTARTTLS() {
        // Create a minimal concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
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

            // The abstract method added in newer Logback versions
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                return null;
            }
        };

        // By default STARTTLS should be disabled (false)
        assertFalse("STARTTLS should be false by default", appender.isSTARTTLS());

        // Enable STARTTLS and verify the getter reflects the change
        appender.setSTARTTLS(true);
        assertTrue("STARTTLS should be true after setting it", appender.isSTARTTLS());

        // Disable STARTTLS again and verify
        appender.setSTARTTLS(false);
        assertFalse("STARTTLS should be false after resetting it", appender.isSTARTTLS());
    }
}
