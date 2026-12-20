package ch.qos.logback.core.recovery;

import ch.qos.logback.core.net.SyslogOutputStream;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.OutputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.UnknownHostException;
import java.net.SocketException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Unit tests for {@link ResilientSyslogOutputStream}.
 *
 * The tests create a real TCP server socket on the loop‑back interface and
 * verify that data written through the {@code ResilientSyslogOutputStream}
 * reaches the server.  They also cover the description, {@code toString()},
 * and the behaviour of {@code openNewOutputStream()} as well as error
 * handling in the constructor.
 */
public class ResilientSyslogOutputStreamTest {

    /**
     * Starts a simple TCP server that accepts a single connection,
     * reads all bytes sent by the client and stores them in a
     * {@code byte[]} that can be inspected by the test.
     */
    private static class SimpleTcpServer implements Runnable {
        private final ServerSocket serverSocket;
        private final CountDownLatch connectionLatch = new CountDownLatch(1);
        private final CountDownLatch dataLatch = new CountDownLatch(1);
        private volatile byte[] receivedData;

        SimpleTcpServer(int port) throws IOException {
            this.serverSocket = new ServerSocket(port);
        }

        int getPort() {
            return serverSocket.getLocalPort();
        }

        void awaitConnection() throws InterruptedException {
            connectionLatch.await(2, TimeUnit.SECONDS);
        }

        void awaitData() throws InterruptedException {
            dataLatch.await(2, TimeUnit.SECONDS);
        }

        byte[] getReceivedData() {
            return receivedData;
        }

        @Override
        public void run() {
            try (Socket client = serverSocket.accept()) {
                connectionLatch.countDown();
                // Read until client closes the connection
                byte[] buffer = new byte[1024];
                int read;
                java.io.ByteArrayOutputStream baos = new java.io.ByteArrayOutputStream();
                while ((read = client.getInputStream().read(buffer)) != -1) {
                    baos.write(buffer, 0, read);
                }
                receivedData = baos.toByteArray();
            } catch (IOException e) {
                // In a test environment we simply ignore – the latch will unblock after timeout.
            } finally {
                dataLatch.countDown();
                try {
                    serverSocket.close();
                } catch (IOException ignored) { }
            }
        }
    }

    @Test
    public void testGetDescription() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream("localhost", 514);
        String expected = "syslog [localhost:514]";
        assertEquals(expected, ros.getDescription());
        ros.close();
    }

    @Test
    public void testToStringContainsClassNameAndHashCode() throws Exception {
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream("localhost", 514);
        String s = ros.toString();
        assertTrue(s.startsWith("c.q.l.c.recovery.ResilientSyslogOutputStream@"));
        // The part after '@' must be an integer (the identity hash code)
        String hashPart = s.substring(s.indexOf('@') + 1);
        try {
            Integer.parseInt(hashPart);
        } catch (NumberFormatException e) {
            fail("toString() hash part is not a number: " + hashPart);
        }
        ros.close();
    }

    @Test
    public void testWriteAndFlushDeliversDataToRemoteHost() throws Exception {
        // 1. Start a simple TCP server on a free port
        SimpleTcpServer server = new SimpleTcpServer(0);
        Thread serverThread = new Thread(server);
        serverThread.start();

        // 2. Wait until the server socket is bound and retrieve the port
        int port = server.getPort();
        assertTrue("Server should be bound to a non‑zero port", port > 0);

        // 3. Create the ResilientSyslogOutputStream that connects to the server
        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream("127.0.0.1", port);

        // 4. Write a known payload
        String payload = "TestMessage123";
        byte[] bytes = payload.getBytes("UTF-8");
        ros.write(bytes);
        ros.flush(); // ensure data is sent

        // 5. Close the client side to let the server finish reading
        ros.close();

        // 6. Wait for the server to receive data
        server.awaitConnection();
        server.awaitData();

        // 7. Verify that the server got exactly the same bytes
        assertArrayEquals("Payload received by server differs", bytes, server.getReceivedData());
    }

    @Test
    public void testOpenNewOutputStreamCreatesSyslogOutputStreamWithSameHostAndPort() throws Exception {
        // Use a dummy reachable host/port (the server does not need to accept the connection for this test)
        SimpleTcpServer dummyServer = new SimpleTcpServer(0);
        Thread t = new Thread(dummyServer);
        t.start();
        int port = dummyServer.getPort();

        ResilientSyslogOutputStream ros = new ResilientSyslogOutputStream("127.0.0.1", port);
        OutputStream newOs = ros.openNewOutputStream();
        assertNotNull(newOs);
        assertTrue(newOs instanceof SyslogOutputStream);
        SyslogOutputStream syslogOs = (SyslogOutputStream) newOs;
        assertEquals("Port of newly opened SyslogOutputStream differs", port, syslogOs.getPort());

        // Clean‑up
        ros.close();
        newOs.close();
        dummyServer.awaitConnection(); // just to unblock the server thread
    }

    @Test(expected = UnknownHostException.class)
    public void testConstructorWithUnknownHostThrowsException() throws Exception {
        // An obviously invalid host name should trigger UnknownHostException
        new ResilientSyslogOutputStream("nonexistent.invalid.host.name", 514);
    }

    @Test(expected = SocketException.class)
    public void testConstructorWithUnreachablePortThrowsException() throws Exception {
        // Port 1 is typically privileged and not reachable for a normal user;
        // using it should provoke a SocketException.
        new ResilientSyslogOutputStream("127.0.0.1", 1);
    }
}
