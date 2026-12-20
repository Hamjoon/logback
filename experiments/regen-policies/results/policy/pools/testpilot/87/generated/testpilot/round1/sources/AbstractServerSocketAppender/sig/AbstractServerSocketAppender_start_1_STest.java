package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
import java.net.ServerSocket;

import static org.junit.Assert.*;

public class AbstractServerSocketAppender_start_1_STest {

    /**
     * A minimal concrete implementation of {@link AbstractServerSocketAppender}
     * that returns a mocked {@link ServerSocket}. All other abstract methods are
     * given dummy implementations because they are not exercised by the
     * {@code start()} method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        private final ServerSocket mockSocket;

        TestAppender(ServerSocket mockSocket) {
            this.mockSocket = mockSocket;
        }

        @Override
        protected ServerSocket createServerSocket() throws IOException {
            // The appender under test will receive this mock.
            return mockSocket;
        }

        // The following methods are abstract in the real class but are not used
        // by the start() logic. Providing trivial implementations satisfies the
        // compiler.
        @Override
        protected String getRemoteHost() {
            return null;
        }

        @Override
        protected int getRemotePort() {
            return 0;
        }

        @Override
        protected String getRemoteAddress() {
            return null;
        }

        @Override
        protected PreSerializationTransformer<Object> getPreSerializationTransformer() {
            // Not needed for this test.
            return null;
        }

        @Override
        protected void append(Object eventObject) {
            // No‑op for the test.
        }
    }

    @Test
    public void testStart() throws Exception {
        // Arrange: create a mock ServerSocket that will be returned by the appender.
        ServerSocket mockSocket = Mockito.mock(ServerSocket.class);

        // Create the concrete test appender with the mocked socket.
        TestAppender appender = new TestAppender(mockSocket);

        // Act: invoke the start method.
        appender.start();

        // Assert: the appender should be marked as started.
        assertTrue("Appender should be started after successful start()", appender.isStarted());

        // Use reflection to verify that the private 'serverSocket' field holds the mock.
        Field serverSocketField = AbstractServerSocketAppender.class.getDeclaredField("serverSocket");
        serverSocketField.setAccessible(true);
        Object fieldValue = serverSocketField.get(appender);
        assertSame("The serverSocket field should contain the mock instance", mockSocket, fieldValue);
    }
}
