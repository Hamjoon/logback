package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.net.AbstractSocketAppender;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.Socket;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class AbstractServerSocketAppender_createServerListener_2_STest {

    @Test
    public void testCreateServerListener() throws Exception {
        // -----------------------------------------------------------------
        // 1. Create a concrete instance of the abstract class
        // -----------------------------------------------------------------
        AbstractServerSocketAppender<Object> appender = new AbstractServerSocketAppender<Object>() {
            // No additional implementation needed for this test
        };
        appender.setName("testAppender");
        appender.setContext(new ContextBase());

        // -----------------------------------------------------------------
        // 2. Mock a ServerSocket and invoke the protected method
        // -----------------------------------------------------------------
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        // The method we are testing is protected, so we use reflection
        Method createServerListenerMethod = AbstractServerSocketAppender.class
                .getDeclaredMethod("createServerListener", ServerSocket.class);
        createServerListenerMethod.setAccessible(true);
        @SuppressWarnings("unchecked")
        ServerListener<RemoteReceiverClient> listener =
                (ServerListener<RemoteReceiverClient>) createServerListenerMethod.invoke(appender, mockServerSocket);

        // -----------------------------------------------------------------
        // 3. Basic sanity checks on the returned listener
        // -----------------------------------------------------------------
        assertNotNull("Listener should not be null", listener);
        // The listener stores the ServerSocket in a field named 'serverSocket'
        Field socketField = listener.getClass().getDeclaredField("serverSocket");
        socketField.setAccessible(true);
        ServerSocket storedSocket = (ServerSocket) socketField.get(listener);
        assertSame("Listener must hold the supplied ServerSocket", mockServerSocket, storedSocket);

        // -----------------------------------------------------------------
        // 4. Prepare a mock client socket to test the createClient() logic
        // -----------------------------------------------------------------
        Socket mockClientSocket = Mockito.mock(Socket.class);
        InetAddress fakeAddress = InetAddress.getByName("127.0.0.1");
        Mockito.when(mockClientSocket.getInetAddress()).thenReturn(fakeAddress);
        Mockito.when(mockClientSocket.getPort()).thenReturn(1234);

        // -----------------------------------------------------------------
        // 5. Invoke the protected createClient(Socket) method via reflection
        // -----------------------------------------------------------------
        Method createClientMethod = listener.getClass()
                .getDeclaredMethod("createClient", Socket.class);
        createClientMethod.setAccessible(true);
        RemoteReceiverClient client = (RemoteReceiverClient) createClientMethod.invoke(listener, mockClientSocket);

        // -----------------------------------------------------------------
        // 6. Verify the RemoteReceiverClient is correctly initialised
        // -----------------------------------------------------------------
        assertNotNull("RemoteReceiverClient should not be null", client);
        assertEquals("Remote host must be set from socket", "127.0.0.1", client.getRemoteHost());
        assertEquals("Remote port must be set from socket", 1234, client.getRemotePort());

        // name is built as: <appender-name>-<host>:<port>
        String expectedNamePrefix = appender.getName() + "-";
        assertThat("Client name should start with appender name", client.getName(), startsWith(expectedNamePrefix));
        assertThat("Client name should contain host and port", client.getName(), containsString("127.0.0.1"));
        assertThat("Client name should contain port", client.getName(), containsString("1234"));

        // context, appender and started flag
        assertSame("Context must be propagated from appender", appender.getContext(), client.getContext());
        assertSame("Appender reference must be set", appender, client.getAppender());
        assertTrue("Client must be started", client.isStarted());
    }
}
