package ch.qos.logback.core.net.server;

import ch.qos.logback.core.util.CloseUtil;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.net.ServerSocket;
import java.net.SocketAddress;

import static org.junit.Assert.*;

public class ServerSocketListener_toString_3_SBTest {

    /**
     * A minimal concrete implementation of the abstract {@link ServerSocketListener}
     * that does nothing but allows us to instantiate the class for testing.
     */
    private static class MinimalServerSocketListener extends ServerSocketListener {

        public MinimalServerSocketListener(int port) {
            super(port);
        }

        /** No‑op implementation – the test creates the {@link ServerSocket} itself. */
        @Override
        public void start() {
            // intentionally left blank
        }

        /** No‑op implementation – not needed for this test. */
        @Override
        public void run() {
            // intentionally left blank
        }
    }

    @Test
    public void testToString() throws Exception {
        // instantiate the concrete subclass; the port value is irrelevant because we will
        // replace the internal ServerSocket with one we create ourselves.
        ServerSocketListener listener = new MinimalServerSocketListener(0);

        // create a real ServerSocket bound to an automatically assigned free port (port 0)
        ServerSocket realSocket = new ServerSocket(0);
        try {
            // inject the ServerSocket into the listener via reflection
            Field ssField = ServerSocketListener.class.getDeclaredField("serverSocket");
            ssField.setAccessible(true);
            ssField.set(listener, realSocket);

            // obtain the expected string by invoking the same utility method used in toString()
            Method socketToString = ServerSocketListener.class
                    .getDeclaredMethod("socketAddressToString", SocketAddress.class);
            socketToString.setAccessible(true);
            SocketAddress localAddress = realSocket.getLocalSocketAddress();
            String expected = (String) socketToString.invoke(null, localAddress);

            // actual value from the overridden toString()
            String actual = listener.toString();

            // verify that the two strings are identical
            assertEquals(
                    "toString() should return the string representation of the local socket address",
                    expected,
                    actual);
        } finally {
            // close the ServerSocket we created and also let CloseUtil attempt to close the listener
            CloseUtil.closeQuietly(realSocket);
            CloseUtil.closeQuietly(listener);
        }
    }
}
