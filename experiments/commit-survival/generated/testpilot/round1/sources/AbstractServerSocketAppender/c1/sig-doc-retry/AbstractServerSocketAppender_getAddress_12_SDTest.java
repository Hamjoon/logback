package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.InetSocketAddress;

/**
 * Tests for {@link AbstractServerSocketAppender#getAddress()}.
 */
public class AbstractServerSocketAppender_getAddress_12_SDTest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * required for instantiation in the test.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected Object buildEventObject(InputStream is) throws java.io.IOException {
            // No real event building needed for this test.
            return null;
        }

        @Override
        public void start() {
            // Prevent the real start logic (which would try to bind a socket).
            // The test manually injects a mock ServerSocket.
        }

        @Override
        public void stop() {
            // No‑op for the test.
        }

        @Override
        public PreSerializationTransformer<Object> getPST() {
            // The PST is not used in this test, so a simple stub is sufficient.
            return null;
        }
    }

    @Test
    public void testGetAddress() throws Exception {
        // Create the concrete appender instance.
        TestAppender appender = new TestAppender();

        // When no ServerSocket is set, getAddress() should return null.
        assertNull("Address should be null before a ServerSocket is injected", appender.getAddress());

        // Prepare a mock ServerSocket with a known address and port.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        InetAddress mockInetAddress = InetAddress.getByName("127.0.0.1");
        Mockito.when(mockSocket.getInetAddress()).thenReturn(mockInetAddress);
        Mockito.when(mockSocket.getLocalPort()).thenReturn(12345);
        // Some implementations use getLocalSocketAddress(); provide a sensible stub.
        Mockito.when(mockSocket.getLocalSocketAddress())
               .thenReturn(new InetSocketAddress(mockInetAddress, 12345));

        // Inject the mock ServerSocket into the appender via reflection.
        Field serverSocketField = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(appender, mockSocket);

        // Verify that getAddress() returns a string containing the expected host and port.
        String address = appender.getAddress();
        assertNotNull("Address should not be null after ServerSocket injection", address);
        assertThat(address,
                Matchers.allOf(
                        Matchers.containsString("127.0.0.1"),
                        Matchers.containsString("12345")
                ));
    }
}
