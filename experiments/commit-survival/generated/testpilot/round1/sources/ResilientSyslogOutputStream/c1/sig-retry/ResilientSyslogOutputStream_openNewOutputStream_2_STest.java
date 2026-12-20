package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.io.OutputStream;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_openNewOutputStream_2_STest {

    /**
     * Helper that tries to obtain the configured syslog host from a {@link SyslogOutputStream}
     * using either a public getter (if present) or, as a fallback, a private field.
     */
    private static String extractHost(SyslogOutputStream stream) throws Exception {
        // First try a public getter – Logback has added one in newer versions.
        try {
            Method getter = SyslogOutputStream.class.getMethod("getSyslogHost");
            return (String) getter.invoke(stream);
        } catch (NoSuchMethodException ignored) {
            // fall‑back to field access
        }

        // The field name has changed a few times across Logback releases.
        // Try the most common candidates.
        String[] possibleNames = {"syslogHost", "host", "address"};
        for (String name : possibleNames) {
            try {
                Field f = SyslogOutputStream.class.getDeclaredField(name);
                f.setAccessible(true);
                return (String) f.get(stream);
            } catch (NoSuchFieldException ignored) {
                // try next candidate
            }
        }
        throw new NoSuchFieldException("Unable to locate syslog host field in SyslogOutputStream");
    }

    /**
     * Helper that tries to obtain the configured syslog port from a {@link SyslogOutputStream}
     * using either a public getter (if present) or, as a fallback, a private field.
     */
    private static int extractPort(SyslogOutputStream stream) throws Exception {
        // First try a public getter.
        try {
            Method getter = SyslogOutputStream.class.getMethod("getSyslogPort");
            return (int) getter.invoke(stream);
        } catch (NoSuchMethodException ignored) {
            // fall‑back to field access
        }

        // Try the known field names.
        String[] possibleNames = {"syslogPort", "port"};
        for (String name : possibleNames) {
            try {
                Field f = SyslogOutputStream.class.getDeclaredField(name);
                f.setAccessible(true);
                return f.getInt(stream);
            } catch (NoSuchFieldException ignored) {
                // try next candidate
            }
        }
        throw new NoSuchFieldException("Unable to locate syslog port field in SyslogOutputStream");
    }

    @Test
    public void testOpenNewOutputStream() throws IOException, Exception {
        // Arrange: create a ResilientSyslogOutputStream with a known host/port.
        String expectedHost = "localhost";
        int expectedPort = 514;
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(expectedHost, expectedPort);

        // Act: open a new underlying SyslogOutputStream.
        OutputStream os = resilient.openNewOutputStream();

        // Assert: the returned stream is not null and of the correct type.
        assertNotNull("openNewOutputStream should not return null", os);
        assertTrue("Returned stream should be a SyslogOutputStream", os instanceof SyslogOutputStream);

        // Verify that the SyslogOutputStream was created with the expected host and port.
        SyslogOutputStream syslogStream = (SyslogOutputStream) os;

        String actualHost = extractHost(syslogStream);
        assertEquals("SyslogOutputStream should be configured with the expected host",
                expectedHost, actualHost);

        int actualPort = extractPort(syslogStream);
        assertEquals("SyslogOutputStream should be configured with the expected port",
                expectedPort, actualPort);
    }
}
