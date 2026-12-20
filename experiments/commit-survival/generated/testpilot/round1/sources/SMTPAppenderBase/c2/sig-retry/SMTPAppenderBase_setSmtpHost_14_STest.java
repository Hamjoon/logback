package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.helpers.CyclicBuffer;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;

/**
 * Tests for {@link SMTPAppenderBase#setSmtpHost(String)}.
 */
public class SMTPAppenderBase_setSmtpHost_14_STest {

    @Test
    public void testSetSmtpHost() throws Exception {
        // Create a minimal concrete subclass of the abstract SMTPAppenderBase
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected void sendBuffer(CyclicBuffer<Object> cb) {
                // no‑op for testing
            }

            @Override
            protected String makeSubject() {
                return "test-subject";
            }

            @Override
            protected void fillBuffer(Object eventObject) {
                // no‑op for testing
            }

            @Override
            protected ch.qos.logback.core.Layout<Object> makeNewToPatternLayout(String pattern) {
                // no‑op for testing – returning null is acceptable for this test
                return null;
            }
        };

        // Verify default value is null before any call
        Field hostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        hostField.setAccessible(true);
        assertNull("smtpHost should be null before setting", hostField.get(appender));

        // Set a normal host name and verify the field is updated
        String host1 = "mail.example.com";
        appender.setSmtpHost(host1);
        assertEquals("smtpHost should be set to the provided value", host1, hostField.get(appender));

        // Set another value (including an empty string) and verify again
        String host2 = "";
        appender.setSmtpHost(host2);
        assertEquals("smtpHost should accept empty strings as provided", host2, hostField.get(appender));

        // Finally set null and verify the field becomes null
        appender.setSmtpHost(null);
        assertNull("smtpHost should be null after setting null", hostField.get(appender));
    }
}
