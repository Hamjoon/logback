package ch.qos.logback.core.net;

import org.junit.Test;
import java.io.OutputStream;
import java.lang.reflect.Field;
import static org.junit.Assert.*;

public class AbstractSocketAppender_setRemoteHost_7_SBTest {

    @Test
    public void testSetRemoteHost() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        // The current version of AbstractSocketAppender declares two abstract
        // methods – getOutputStream() and getPST().  Both are implemented here
        // with dummy bodies because the test does not need a real socket.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            @Override
            protected OutputStream getOutputStream() {
                // No actual socket is needed for this test.
                return null;
            }

            @Override
            protected OutputStream getPST() {
                // Dummy implementation to satisfy the abstract contract.
                return null;
            }
        };

        // Verify the default value of the private field 'remoteHost' is null.
        Field remoteHostField = AbstractSocketAppender.class.getDeclaredField("remoteHost");
        remoteHostField.setAccessible(true);
        assertNull("remoteHost should be null before setting", remoteHostField.get(appender));

        // Set a non‑null host and verify the field is updated.
        String host = "logback.example.com";
        appender.setRemoteHost(host);
        assertEquals("remoteHost should be set to the provided value", host,
                (String) remoteHostField.get(appender));

        // Set null and verify the field becomes null again.
        appender.setRemoteHost(null);
        assertNull("remoteHost should be null after setting null", remoteHostField.get(appender));
    }
}
