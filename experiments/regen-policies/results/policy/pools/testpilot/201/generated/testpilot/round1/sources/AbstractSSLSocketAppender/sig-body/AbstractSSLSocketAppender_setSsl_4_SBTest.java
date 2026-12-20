package ch.qos.logback.core.net;

import ch.qos.logback.core.net.ssl.SSLConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.lang.reflect.Field;

/**
 * Tests for {@link AbstractSSLSocketAppender#setSsl(SSLConfiguration)}.
 */
public class AbstractSSLSocketAppender_setSsl_4_SBTest {

    @Test
    public void testSetSsl() {
        // Create a minimal concrete instance of the abstract class
        AbstractSSLSocketAppender<Object> appender = new AbstractSSLSocketAppender<Object>() {
            @Override
            protected void append(Object eventObject) {
                // no‑op
            }
        };

        // Mock an SSLConfiguration instance
        SSLConfiguration mockSsl = Mockito.mock(SSLConfiguration.class);

        // Invoke the method under test
        appender.setSsl(mockSsl);

        // Verify that the internal 'ssl' field now references the mock instance
        try {
            Field sslField = AbstractSSLSocketAppender.class.getDeclaredField("ssl");
            sslField.setAccessible(true);
            Object fieldValue = sslField.get(appender);
            assertSame("The ssl field should be set to the provided SSLConfiguration", mockSsl, fieldValue);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while accessing the 'ssl' field: " + e);
        }
    }
}
