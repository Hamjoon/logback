package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;

import static org.junit.Assert.*;

public class AbstractSocketAppender_setRemoteHost_7_STest {

    @Test
    public void testSetRemoteHost() {
        // Create a minimal concrete instance of the abstract class.
        AbstractSocketAppender<Object> appender = new AbstractSocketAppender<Object>() {
            /**
             * Provide a dummy implementation of the abstract {@code getPST()} method.
             * The real socket appender would return an {@link OutputStream} connected to a
             * remote socket. For the purpose of this unit test we only need a non‑null
             * stream, so a {@link ByteArrayOutputStream} is sufficient.
             */
            @Override
            protected OutputStream getPST() throws IOException {
                return new ByteArrayOutputStream();
            }
        };

        // Verify default value is null.
        assertNull("Remote host should be null before setting", appender.getRemoteHost());

        // Set a non‑null host and verify it is stored correctly.
        String host = "logback.example.org";
        appender.setRemoteHost(host);
        assertEquals("Remote host should be set to the provided value", host, appender.getRemoteHost());

        // Set the host to null and verify the field is cleared.
        appender.setRemoteHost(null);
        assertNull("Remote host should be null after setting to null", appender.getRemoteHost());
    }
}
