package ch.qos.logback.core.net.server;

import org.junit.Test;
import static org.junit.Assert.*;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.InetAddress;

/**
 * Tests for {@link AbstractServerSocketAppender#getInetAddress()}.
 */
public class AbstractServerSocketAppender_getInetAddress_7_STest {

    /**
     * Use the concrete {@link ServerSocketAppender} provided by Logback
     * so we do not have to implement any abstract methods ourselves.
     */
    private static class TestAppender extends ServerSocketAppender<Object> {
        // No additional implementation needed – all abstract members are already
        // satisfied by the concrete superclass.
    }

    @Test
    public void testGetInetAddress() throws Exception {
        // Arrange: create the concrete appender and configure the remote host.
        TestAppender appender = new TestAppender();

        // The field "remoteHost" in AbstractServerSocketAppender is protected.
        // Some Logback versions do not expose a public setter, so we set it
        // directly via reflection.
        Field remoteHostField = AbstractServerSocketAppender.class
                .getDeclaredField("remoteHost");
        remoteHostField.setAccessible(true);
        remoteHostField.set(appender, "127.0.0.1");

        // Act: invoke the protected getInetAddress() method via reflection.
        Method getInetAddressMethod = AbstractServerSocketAppender.class
                .getDeclaredMethod("getInetAddress");
        getInetAddressMethod.setAccessible(true);
        InetAddress result = (InetAddress) getInetAddressMethod.invoke(appender);

        // Assert: the returned address matches the expected loop‑back address.
        assertNotNull("InetAddress should not be null", result);
        InetAddress expected = InetAddress.getByName("127.0.0.1");
        assertEquals("InetAddress should correspond to the configured remote host",
                expected, result);
    }
}
