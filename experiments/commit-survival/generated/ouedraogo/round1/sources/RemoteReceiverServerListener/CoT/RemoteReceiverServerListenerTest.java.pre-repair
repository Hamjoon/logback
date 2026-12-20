package ch.qos.logback.core.net.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import org.hamcrest.Matchers;

/**
 * JUnit‑4 test suite for {@link RemoteReceiverServerListener}.
 *
 * The tests cover:
 *   1. Public API discovery.
 *   2. Basic functional verification of each public method.
 *   3. Edge‑case and exceptional behaviour (null arguments, closed sockets, etc.).
 *
 * Real {@link ServerSocket} and {@link Socket} instances are used – no mocking
 * or subclassing of library abstractions is performed, as required.
 */
public class RemoteReceiverServerListenerTest {

    /* --------------------------------------------------------------------- */
    /*  1. List of public methods (including inherited ones)                 */
    /* --------------------------------------------------------------------- */
    // RemoteReceiverServerListener(ServerSocket serverSocket)
    // RemoteReceiverClient acceptClient() throws IOException
    // void close()
    // String toString()

    /* --------------------------------------------------------------------- */
    /*  2. Basic functionality tests                                         */
    /* --------------------------------------------------------------------- */

    /** Verify that the constructor accepts a valid {@link ServerSocket}. */
    @Test
    public void testConstructorCreatesListener() throws IOException {
        ServerSocket ss = new ServerSocket(0); // 0 ⇒ any free port
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(ss);
        assertNotNull("Listener should be instantiated", listener);
        // clean‑up
        listener.close();
    }

    /**
     * When a remote socket connects, {@code acceptClient()} must return a
     * non‑null {@link RemoteReceiverClient} whose concrete type is
     * {@code RemoteReceiverStreamClient}.
     */
    @Test
    public void testAcceptClientCreatesRemoteReceiverClient() throws Exception {
        ServerSocket ss = new ServerSocket(0);
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(ss);

        // Start a client that connects to the server socket.
        Thread connector = new Thread(() -> {
            try (Socket s = new Socket("localhost", ss.getLocalPort())) {
                // keep the socket alive a little while so the listener can read it
                Thread.sleep(200);
            } catch (Exception ignored) {
            }
        });
        connector.start();

        RemoteReceiverClient client = listener.acceptClient();

        assertNotNull("acceptClient() must return a client", client);
        // The concrete implementation is RemoteReceiverStreamClient (package‑private)
        assertThat("client should be an instance of RemoteReceiverStreamClient",
                client.getClass().getSimpleName(),
                Matchers.equalTo("RemoteReceiverStreamClient"));

        // clean‑up
        client.close();
        listener.close();
        connector.join();
    }

    /** {@code close()} must be safe to call multiple times. */
    @Test
    public void testCloseIsIdempotent() throws IOException {
        ServerSocket ss = new ServerSocket(0);
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(ss);
        // first close – should close the underlying ServerSocket
        listener.close();
        // second close – must **not** throw any exception
        listener.close();
    }

    /** {@code toString()} should never return {@code null} and should contain the class name. */
    @Test
    public void testToStringReturnsMeaningfulValue() throws IOException {
        ServerSocket ss = new ServerSocket(0);
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(ss);
        String representation = listener.toString();

        assertNotNull("toString() must not return null", representation);
        assertThat("toString() should contain class name",
                representation,
                Matchers.containsString(RemoteReceiverServerListener.class.getSimpleName()));

        // clean‑up
        listener.close();
    }

    /* --------------------------------------------------------------------- */
    /*  3. Edge‑case / exception handling tests                               */
    /* --------------------------------------------------------------------- */

    /** Passing {@code null} to the constructor must result in NPE (as per super‑class contract). */
    @Test(expected = NullPointerException.class)
    public void testConstructorRejectsNullServerSocket() {
        new RemoteReceiverServerListener(null);
    }

    /**
     * After the listener has been closed, invoking {@code acceptClient()}
     * must throw an {@link IOException}.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientAfterCloseThrowsIOException() throws Exception {
        ServerSocket ss = new ServerSocket(0);
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(ss);
        listener.close();               // close underlying ServerSocket
        listener.acceptClient();        // should fail
    }

    /**
     * Verify that {@code acceptClient()} propagates an {@link IOException}
     * when the underlying {@link ServerSocket} cannot accept a connection
     * (e.g., because it has been bound to an invalid port after being closed).
     * This is simulated by closing the server socket **before** calling
     * {@code acceptClient()}.
     */
    @Test(expected = IOException.class)
    public void testAcceptClientWhenServerSocketClosedExternally() throws Exception {
        ServerSocket ss = new ServerSocket(0);
        RemoteReceiverServerListener listener = new RemoteReceiverServerListener(ss);
        // Close the ServerSocket directly, bypassing the listener's close()
        ss.close();
        // Now acceptClient() must fail with IOException
        listener.acceptClient();
    }

    /* --------------------------------------------------------------------- */
    /*  Helper methods (none needed for this simple class)                    */
    /* --------------------------------------------------------------------- */
}
