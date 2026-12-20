package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.io.OutputStream;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

/**
 * Tests the {@link ResilientSyslogOutputStream#openNewOutputStream()} method.
 * The test verifies that a {@link SyslogOutputStream} is created with the
 * expected host and port values supplied to the {@link ResilientSyslogOutputStream}
 * constructor.
 *
 * <p>The original test accessed the private fields {@code syslogHost} and {@code port}
 * directly via reflection. In newer versions of Logback these fields have been
 * renamed (or are no longer present), causing a {@code NoSuchFieldException}.
 * This fixed version first tries to read the values through the public accessor
 * methods {@code getSyslogHost()} and {@code getPort()}. If those methods are not
 * available, it falls back to reflective field access, trying both the old
 * field names and the newer ones.</p>
 */
public class ResilientSyslogOutputStream_openNewOutputStream_2_SBTest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Arrange: define expected host and port
        String expectedHost = "localhost";
        int expectedPort = 514;

        // Create the ResilientSyslogOutputStream under test
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(expectedHost, expectedPort);

        // Act: invoke the method under test
        OutputStream os = resilient.openNewOutputStream();

        // Assert: the returned stream is not null and of the correct type
        assertNotNull("openNewOutputStream() must not return null", os);
        assertTrue("Returned stream should be a SyslogOutputStream", os instanceof SyslogOutputStream);

        SyslogOutputStream syslogOs = (SyslogOutputStream) os;

        // Verify host
        String actualHost = readHost(syslogOs);
        assertEquals("SyslogOutputStream should be configured with the expected host",
                expectedHost, actualHost);

        // Verify port
        int actualPort = readPort(syslogOs);
        assertEquals("SyslogOutputStream should be configured with the expected port",
                expectedPort, actualPort);
    }

    /**
     * Retrieves the configured host from a {@link SyslogOutputStream}.
     * Tries the public getter first; if unavailable, falls back to reflection.
     */
    private String readHost(SyslogOutputStream syslogOs) throws Exception {
        // 1. Try public getter
        try {
            Method getter = SyslogOutputStream.class.getMethod("getSyslogHost");
            Object value = getter.invoke(syslogOs);
            if (value instanceof String) {
                return (String) value;
            }
        } catch (NoSuchMethodException ignored) {
            // continue to reflection fallback
        }

        // 2. Try field names that have been used historically
        String[] possibleFieldNames = {"syslogHost", "host", "syslogHostName"};
        for (String fieldName : possibleFieldNames) {
            try {
                Field f = SyslogOutputStream.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                Object value = f.get(syslogOs);
                if (value instanceof String) {
                    return (String) value;
                }
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }

        throw new IllegalStateException("Unable to determine syslog host from SyslogOutputStream");
    }

    /**
     * Retrieves the configured port from a {@link SyslogOutputStream}.
     * Tries the public getter first; if unavailable, falls back to reflection.
     */
    private int readPort(SyslogOutputStream syslogOs) throws Exception {
        // 1. Try public getter
        try {
            Method getter = SyslogOutputStream.class.getMethod("getPort");
            Object value = getter.invoke(syslogOs);
            if (value instanceof Integer) {
                return (Integer) value;
            }
        } catch (NoSuchMethodException ignored) {
            // continue to reflection fallback
        }

        // 2. Try field names that have been used historically
        String[] possibleFieldNames = {"port", "syslogPort"};
        for (String fieldName : possibleFieldNames) {
            try {
                Field f = SyslogOutputStream.class.getDeclaredField(fieldName);
                f.setAccessible(true);
                return f.getInt(syslogOs);
            } catch (NoSuchFieldException ignored) {
                // try next name
            }
        }

        throw new IllegalStateException("Unable to determine syslog port from SyslogOutputStream");
    }
}
