package ch.qos.logback.core.net;

import ch.qos.logback.core.Layout;
import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Test for {@link SMTPAppenderBase#getSmtpHost()}.
 */
public class SMTPAppenderBase_getSmtpHost_16_SBDTest {

    @Test
    public void testGetSmtpHost() throws Exception {
        // Create a minimal concrete instance of the abstract class.
        SMTPAppenderBase<Object> appender = new SMTPAppenderBase<Object>() {
            @Override
            protected Layout<Object> makeSubjectLayout() {
                return null; // not needed for this test
            }
        };

        String expectedHost = "smtp.example.com";

        // Try to use the public setter if it exists; otherwise set the field directly.
        try {
            Method setter = appender.getClass().getMethod("setSMTPHost", String.class);
            setter.invoke(appender, expectedHost);
        } catch (NoSuchMethodException nsme) {
            // Fallback: access the private field directly.
            Field hostField = SMTPAppenderBase.class.getDeclaredField("smtpHost");
            hostField.setAccessible(true);
            hostField.set(appender, expectedHost);
        }

        // Verify that the getter returns the value we set.
        assertEquals("The SMTP host returned by getSmtpHost() should match the value set earlier.",
                     expectedHost, appender.getSmtpHost());
    }
}
