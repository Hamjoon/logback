package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import java.io.OutputStream;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setRemoteHost_7_SBTest {

    @Test
    public void testSetRemoteHost() throws Exception {
        // Create a minimal concrete subclass of the abstract class
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected OutputStream getOutputStream() {
                // No actual socket is needed for this test
                return null;
            }
        };

        // Verify default value is null
        Field remoteHostField = AbstractSocketAppender.class.getDeclaredField("remoteHost");
        remoteHostField.setAccessible(true);
        assertNull("remoteHost should be null before setting", remoteHostField.get(appender));

        // Set a non‑null host and verify the field is updated
        String host = "logback.example.com";
        appender.setRemoteHost(host);
        assertEquals("remoteHost should be set to the provided value", host,
                (String) remoteHostField.get(appender));

        // Set null and verify the field becomes null again
        appender.setRemoteHost(null);
        assertNull("remoteHost should be null after setting null", remoteHostField.get(appender));
    }
}
