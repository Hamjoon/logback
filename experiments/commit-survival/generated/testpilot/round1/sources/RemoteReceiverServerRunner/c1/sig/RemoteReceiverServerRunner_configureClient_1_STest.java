package ch.qos.logback.core.net.server;

import ch.qos.logback.core.net.server.RemoteReceiverServerRunner;
import ch.qos.logback.core.net.server.RemoteReceiverClient;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.net.Socket;

/**
 * Tests the protected {@code configureClient(RemoteReceiverClient)} method of
 * {@link RemoteReceiverServerRunner}. The method is exercised via a thin
 * subclass that exposes it as {@code public}.
 */
public class RemoteReceiverServerRunner_configureClient_1_STest {

    /** Subclass that makes the protected method accessible for testing. */
    static class TestRunner extends RemoteReceiverServerRunner {
        boolean configureClientPublic(RemoteReceiverClient client) {
            return super.configureClient(client);
        }
    }

    @Test
    public void testConfigureClient() throws Exception {
        // Arrange: mock a client and its underlying socket
        RemoteReceiverClient client = Mockito.mock(RemoteReceiverClient.class);
        Socket socket = Mockito.mock(Socket.class);
        Mockito.when(client.getSocket()).thenReturn(socket);
        // The configureClient method is expected to call setSoTimeout on the socket.
        // Stub it to do nothing (avoid checked IOException).
        Mockito.doNothing().when(socket).setSoTimeout(Mockito.anyInt());

        TestRunner runner = new TestRunner();

        // Act: invoke the method under test
        boolean result = runner.configureClientPublic(client);

        // Assert: the method should report success
        assertTrue("configureClient should return true on successful configuration", result);
        // Verify that the socket was indeed configured
        Mockito.verify(socket).setSoTimeout(Mockito.anyInt());
    }
}
