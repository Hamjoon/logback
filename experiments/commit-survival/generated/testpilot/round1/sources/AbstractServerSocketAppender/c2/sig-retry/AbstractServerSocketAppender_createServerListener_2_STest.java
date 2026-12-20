package ch.qos.logback.core.net.server;

import ch.qos.logback.core.AppenderBase;
import ch.qos.logback.core.ContextBase;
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
            @Override
            public PreSerializationTransformer<Object> getPST() {
                // a trivial transformer – just returns the event unchanged
                return new PreSerializationTransformer<Object>() {
                    @Override
                    public Object transform(Object event) {
                        return event;
                    }
                };
            }
        };
        appender.setName("testAppender");
        appender.setContext(new ContextBase());

        // -----------------------------------------------------------------
        // 2. Mock a ServerSocket and invoke the protected method
        // -----------------------------------------------------------------
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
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

        // remoteHost
        Field hostField = client.getClass().getDeclaredField("remoteHost");
        hostField.setAccessible(true);
        String remoteHost = (String) hostField.get(client);
        assertEquals("Remote host must be set from socket", "127.0.0.1", remoteHost);

        // remotePort
        Field portField = client.getClass().getDeclaredField("remotePort");
        portField.setAccessible(true);
        int remotePort = portField.getInt(client);
        assertEquals("Remote port must be set from socket", 1234, remotePort);

        // name (built as <appender-name>-<host>:<port>)
        Field nameField = client.getClass().getDeclaredField("name");
        nameField.setAccessible(true);
        String clientName = (String) nameField.get(client);
        String expectedPrefix = appender.getName() + "-";
        assertThat("Client name should start with appender name", clientName, startsWith(expectedPrefix));
        assertThat("Client name should contain host", clientName, containsString("127.0.0.1"));
        assertThat("Client name should contain port", clientName, containsString("1234"));

        // appender reference
        Field appenderField = client.getClass().getDeclaredField("appender");
        appenderField.setAccessible(true);
        Object storedAppender = appenderField.get(client);
        assertSame("Appender reference must be set", appender, storedAppender);

        // context propagation (inherited from AppenderBase)
        assertSame("Context must be propagated from appender", appender.getContext(), client.getContext());

        // started flag – RemoteReceiverClient extends AppenderBase, so isStarted() is public
        assertTrue("Client must be started", client.isStarted());
    }
}
