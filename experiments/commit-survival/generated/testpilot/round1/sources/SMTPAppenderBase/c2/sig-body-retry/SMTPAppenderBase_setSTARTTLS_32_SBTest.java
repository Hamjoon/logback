package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import ch.qos.logback.core.boolex.EventEvaluator;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSTARTTLS_32_SBTest {

    @Test
    public void testSetSTARTTLS() throws Exception {
        // Create a concrete instance of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            public String getSubject() {
                return "dummy-subject";
            }

            @Override
            public Layout<Object> getLayout() {
                return null;
            }

            @Override
            public EventEvaluator<Object> getEvaluator() {
                return null;
            }

            // The abstract method that must be implemented; returning null is sufficient for this test
            @Override
            protected Layout<Object> makeNewToPatternLayout(String pattern) {
                return null;
            }
        };

        // Access the private 'starttls' field via reflection
        Field starttlsField = SMTPAppenderBase.class.getDeclaredField("starttls");
        starttlsField.setAccessible(true);

        // Verify default value (should be false)
        assertFalse((Boolean) starttlsField.get(appender));

        // Set to true and verify
        appender.setSTARTTLS(true);
        assertTrue((Boolean) starttlsField.get(appender));

        // Set back to false and verify
        appender.setSTARTTLS(false);
        assertFalse((Boolean) starttlsField.get(appender));
    }
}
