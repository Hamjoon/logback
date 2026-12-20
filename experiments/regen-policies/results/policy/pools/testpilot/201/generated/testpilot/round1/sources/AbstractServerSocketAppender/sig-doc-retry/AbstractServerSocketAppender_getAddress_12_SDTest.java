package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.net.InetAddress;
import java.net.ServerSocket;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class AbstractServerSocketAppender_getAddress_12_SDTest {

    // Minimal concrete implementation of the abstract class
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        @Override
        protected void append(Object eventObject) {
            // no‑op for testing
        }

        // Abstract method required by AbstractServerSocketAppender
        @Override
        protected PatternLayoutEncoder getPST() {
            // Not needed for this test – return null
            return null;
        }
    }

    @Test
    public void testGetAddress() throws Exception {
        // Arrange: create appender and a mocked ServerSocket
        TestAppender appender = new TestAppender();

        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);
        InetAddress mockInet = InetAddress.getByName("127.0.0.1");
        Mockito.when(mockSocket.getInetAddress()).thenReturn(mockInet);
        Mockito.when(mockSocket.getLocalPort()).thenReturn(12345);

        // Inject the mock into the private 'serverSocket' field
        Field ssField = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
        ssField.setAccessible(true);
        ssField.set(appender, mockSocket);

        // Act: retrieve the address string
        String address = appender.getAddress();

        // Assert: the address contains the expected host and port
        assertNotNull("Address should not be null", address);
        assertThat(address, allOf(
                containsString("127.0.0.1"),
                containsString("12345")
        ));
    }
}
