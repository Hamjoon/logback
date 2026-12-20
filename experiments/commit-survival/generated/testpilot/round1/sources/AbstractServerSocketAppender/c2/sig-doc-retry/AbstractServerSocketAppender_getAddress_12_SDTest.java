package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;

/**
 * Tests for {@link AbstractServerSocketAppender#getAddress()}.
 */
public class AbstractServerSocketAppender_getAddress_12_SDTest {

    @Test
    public void testGetAddress() throws Exception {
        // Create a minimal concrete subclass of the abstract class.
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            @Override
            protected void startServer() {
                // no‑op for the test
            }

            @Override
            protected void stopServer() {
                // no‑op for the test
            }

            @Override
            protected void append(Object eventObject) {
                // no‑op for the test
            }

            // AbstractServerSocketAppender declares this abstract method.
            @Override
            protected PreSerializationTransformer<Object> getPST() {
                // A trivial transformer sufficient for the test.
                return new PreSerializationTransformer<Object>() {
                    @Override
                    public byte[] transform(Object event) {
                        return new byte[0];
                    }
                };
            }
        };

        // Mock a ServerSocket that returns a known address and port.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        InetAddress mockInet = Mockito.mock(InetAddress.class);
        Mockito.when(mockInet.getHostAddress()).thenReturn("127.0.0.1");
        Mockito.when(mockSocket.getInetAddress()).thenReturn(mockInet);
        Mockito.when(mockSocket.getLocalPort()).thenReturn(12345);

        // Inject the mock ServerSocket into the appender via reflection.
        Field serverSocketField = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        serverSocketField.set(appender, mockSocket);

        // Verify that getAddress() builds the expected string.
        String address = appender.getAddress();
        assertEquals("127.0.0.1:12345", address);
    }
}
