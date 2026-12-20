package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SMTPAppenderBase_setSMTPHost_13_STest {

    /**
     * Minimal concrete implementation of {@link SMTPAppenderBase} so that we can
     * instantiate it in the test. Only the abstract {@code makeSubjectLayout}
     * method is required; the implementation can safely return {@code null}
     * because the test does not exercise any layout functionality.
     */
    private static class TestAppender extends SMTPAppenderBase {
        @Override
        protected Layout makeSubjectLayout() {
            return null;
        }
    }

    @Test
    public void testSetSMTPHost() throws Exception {
        // Arrange: create a concrete instance of the abstract base class
        TestAppender appender = new TestAppender();

        // Access the private field that stores the host name
        Field smtpHostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
        smtpHostField.setAccessible(true);

        // Act & Assert 1: set a normal host name and verify the field is updated
        String host1 = "mail.example.com";
        appender.setSMTPHost(host1);
        assertEquals("SMTP host should be set to the provided value", host1, smtpHostField.get(appender));

        // Act & Assert 2: set null and verify the field becomes null
        appender.setSMTPHost(null);
        assertNull("SMTP host should be null after setting null", smtpHostField.get(appender));

        // Act & Assert 3: set an empty string and verify the field reflects it
        String host3 = "";
        appender.setSMTPHost(host3);
        assertEquals("SMTP host should accept empty string", host3, smtpHostField.get(appender));
    }
}
