package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;

import java.io.OutputStream;
import java.lang.reflect.Method;

import static org.junit.Assert.*;

public class ResilientSyslogOutputStream_openNewOutputStream_2_STest {

    @Test
    public void testOpenNewOutputStream() throws Exception {
        // Arrange: create a ResilientSyslogOutputStream with dummy parameters.
        // The facility value can be any valid integer; we use 0 (kernel messages) here.
        ResilientSyslogOutputStream resilient = new ResilientSyslogOutputStream(
                "dummyHost",
                12345,
                0);

        // Act: invoke the (private) openNewOutputStream() method via reflection.
        Method openMethod = ResilientSyslogOutputStream.class
                .getDeclaredMethod("openNewOutputStream");
        openMethod.setAccessible(true);
        OutputStream result = (OutputStream) openMethod.invoke(resilient);

        // Assert: the method should return a non‑null SyslogOutputStream instance.
        assertNotNull("openNewOutputStream should not return null", result);
        assertTrue("Result should be an instance of SyslogOutputStream",
                result instanceof SyslogOutputStream);
    }
}
