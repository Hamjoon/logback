package ch.qos.logback.core.net;

import ch.qos.logback.core.AppenderBase;
import org.junit.Test;
import static org.junit.Assert.*;
import java.lang.reflect.Field;
import java.io.OutputStream;
import java.io.IOException;

/**
 * Tests for {@link AbstractSocketAppender#setRemoteHost(String)}.
 */
public class AbstractSocketAppender_setRemoteHost_7_STest {

    /**
     * Verifies that {@code setRemoteHost} correctly updates the internal
     * {@code remoteHost} field. The test also checks that a {@code null}
     * argument is accepted and stored as {@code null}.
     */
    @Test
    public void testSetRemoteHost() throws Exception {
        // Arrange: create a minimal concrete subclass of the abstract class.
        class TestSocketAppender extends AbstractSocketAppender<Object> {
            @Override
            public void start() { /* no‑op */ }

            @Override
            public void stop() { /* no‑op */ }

            @Override
            protected void append(Object eventObject) { /* no‑op */ }

            // AbstractSocketAppender declares this abstract method; we provide a stub.
            @Override
            protected OutputStream getPST() throws IOException {
                return null;
            }
        }

        TestSocketAppender appender = new TestSocketAppender();

        // Act & Assert: set a non‑null host and verify the field value.
        String host = "example.com";
        appender.setRemoteHost(host);

        Field remoteHostField = AbstractSocketAppender.class.getDeclaredField("remoteHost");
        remoteHostField.setAccessible(true);
        assertEquals("The remoteHost field should contain the value set via setRemoteHost",
                     host, remoteHostField.get(appender));

        // Act & Assert: set a null host and verify the field is cleared.
        appender.setRemoteHost(null);
        assertNull("The remoteHost field should be null after setting a null value",
                   remoteHostField.get(appender));
    }
}
