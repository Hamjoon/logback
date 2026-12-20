package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.OutputStream;
import java.lang.reflect.Method;

/**
 * Tests the {@code openNewOutputStream()} method of {@link ResilientSyslogOutputStream}.
 * The method is package‑private (or protected) in the production code, therefore we
 * access it via reflection. The test verifies that a non‑null {@link SyslogOutputStream}
 * instance is created and that each invocation yields a distinct object.
 */
public class ResilientSyslogOutputStream_openNewOutputStream_2_STest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Arrange: create a ResilientSyslogOutputStream using the constructor that the
        // production class actually provides (host, port).
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream("localhost", 514);

        // If the class offers a setter for reconnection delay, use it; otherwise ignore.
        try {
            Method setDelay = ResilientSyslogOutputStream.class
                    .getMethod("setReconnectionDelay", int.class);
            setDelay.invoke(resilient, 0);
        } catch (NoSuchMethodException ignored) {
            // No setter – nothing to configure.
        }

        // Obtain the (protected/package‑private) method via reflection.
        Method openMethod = ResilientSyslogOutputStream.class
                .getDeclaredMethod("openNewOutputStream");
        openMethod.setAccessible(true);

        // Act: invoke the method twice.
        OutputStream first = (OutputStream) openMethod.invoke(resilient);
        OutputStream second = (OutputStream) openMethod.invoke(resilient);

        // Assert: both results are non‑null and are instances of SyslogOutputStream.
        assertNotNull("First output stream should not be null", first);
        assertNotNull("Second output stream should not be null", second);
        assertTrue("First stream should be a SyslogOutputStream",
                first instanceof SyslogOutputStream);
        assertTrue("Second stream should be a SyslogOutputStream",
                second instanceof SyslogOutputStream);

        // Each call must create a new SyslogOutputStream instance.
        assertNotSame("Each call should create a new SyslogOutputStream instance", first, second);
    }
}
