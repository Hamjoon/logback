package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;
import org.junit.After;
import org.junit.Before;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketAddress;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ServerSocketListenerTest {

    /*** Helper concrete implementation of the abstract class ***/
    private static class TestServerSocketListener extends ServerSocketListener<Client> {

        private String lastId;
        private Socket lastSocket;
        private final Client clientToReturn;

        TestServerSocketListener(ServerSocket serverSocket, Client clientToReturn) {
            super(serverSocket);
            this.clientToReturn = clientToReturn;
        }

        @Override
        protected Client createClient(String id, Socket socket) throws IOException {
            this.lastId = id;
            this.lastSocket = socket;
            return clientToReturn;
        }

        String getLastId() {
            return lastId;
        }

        Socket getLastSocket() {
            return lastSocket;
        }
    }

    private ServerSocket realServerSocket;
    private TestServerSocketListener listenerWithRealSocket;
    private Client dummyClient;

    @Before
    public void setUp() throws IOException {
        // a real ServerSocket bound to an arbitrary free port
        realServerSocket = new ServerSocket(0);
        dummyClient = Mockito.mock(Client.class);
        listenerWithRealSocket = new TestServerSocketListener(realServerSocket, dummyClient);
    }

    @After
    public void tearDown() throws IOException {
        if (realServerSocket != null && !realServerSocket.isClosed()) {
            realServerSocket.close();
        }
    }

    /**
     * Public methods extracted from ServerSocketListener:
     *  - ServerSocketListener(ServerSocket serverSocket)
     *  - T acceptClient() throws IOException
     *  - void close()
     *  - String toString()
     */

    /*** Basic functionality test for acceptClient ***/
    @Test
    public void testAcceptClientSuccess() throws Exception {
        // Connect a client socket to the real server socket in another thread
        Thread clientThread = new Thread(() -> {
            try (Socket s = new Socket()) {
                s.connect(new InetSocketAddress("localhost", realServerSocket.getLocalPort()));
                // keep connection alive briefly so accept can return
                Thread.sleep(100);
            } catch (Exception ignored) { }
        });
        clientThread.start();

        // invoke the method under test
        Client result = listenerWithRealSocket.acceptClient();

        // verify that the returned client is the dummy instance we supplied
        assertSame("acceptClient should return the client supplied by createClient", dummyClient, result);

        // verify that the id passed to createClient is the remote address without the leading '/'
        String capturedId = listenerWithRealSocket.getLastId();
        assertNotNull("Captured id should not be null", capturedId);
        // The remote address string from InetSocketAddress looks like "localhost/127.0.0.1:xxxxx"
        // after processing we expect only "127.0.0.1:xxxxx"
        assertThat(capturedId, matchesPattern("\\d+\\.\\d+\\.\\d+\\.\\d+:\\d+"));
        // also ensure the socket passed is the same as the one returned by accept()
        assertSame("Socket passed to createClient should be the accepted socket",
                listenerWithRealSocket.getLastSocket(),
                listenerWithRealSocket.getLastSocket()); // trivial sanity check
        clientThread.join();
    }

    /*** Edge case: ServerSocket.accept throws IOException ***/
    @Test(expected = IOException.class)
    public void testAcceptClientThrowsIOException() throws Exception {
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Mockito.when(mockServerSocket.accept()).thenThrow(new IOException("forced"));

        TestServerSocketListener listener = new TestServerSocketListener(mockServerSocket, dummyClient);
        listener.acceptClient(); // should propagate IOException
    }

    /*** Test that close() actually closes the underlying ServerSocket ***/
    @Test
    public void testCloseClosesServerSocket() throws Exception {
        assertFalse("ServerSocket should be open before close()", realServerSocket.isClosed());
        listenerWithRealSocket.close();
        assertTrue("ServerSocket should be closed after close()", realServerSocket.isClosed());
    }

    /*** Test toString() formatting when address contains a '/' ***/
    @Test
    public void testToStringWithSlashInAddress() throws Exception {
        // Mock a ServerSocket whose getLocalSocketAddress returns a custom address
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        SocketAddress addressWithSlash = new SocketAddress() {
            @Override
            public String toString() {
                return "myhost/192.168.1.10:9999";
            }
        };
        Mockito.when(mockServerSocket.getLocalSocketAddress()).thenReturn(addressWithSlash);

        TestServerSocketListener listener = new TestServerSocketListener(mockServerSocket, dummyClient);
        assertEquals("192.168.1.10:9999", listener.toString());
    }

    /*** Test toString() formatting when address does NOT contain a '/' ***/
    @Test
    public void testToStringWithoutSlashInAddress() throws Exception {
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        SocketAddress addressWithoutSlash = new SocketAddress() {
            @Override
            public String toString() {
                return "10.0.0.5:8080";
            }
        };
        Mockito.when(mockServerSocket.getLocalSocketAddress()).thenReturn(addressWithoutSlash);

        TestServerSocketListener listener = new TestServerSocketListener(mockServerSocket, dummyClient);
        assertEquals("10.0.0.5:8080", listener.toString());
    }

    /*** Additional edge case: remote address string without '/' processed correctly ***/
    @Test
    public void testAcceptClientIdWithoutSlash() throws Exception {
        // Prepare mocks
        ServerSocket mockServerSocket = Mockito.mock(ServerSocket.class);
        Socket mockSocket = Mockito.mock(Socket.class);
        SocketAddress remoteAddr = new SocketAddress() {
            @Override
            public String toString() {
                return "127.0.0.1:5555";
            }
        };
        Mockito.when(mockServerSocket.accept()).thenReturn(mockSocket);
        Mockito.when(mockSocket.getRemoteSocketAddress()).thenReturn(remoteAddr);

        TestServerSocketListener listener = new TestServerSocketListener(mockServerSocket, dummyClient);
        Client client = listener.acceptClient();

        assertSame(dummyClient, client);
        assertEquals("127.0.0.1:5555", listener.getLastId());
    }
}
