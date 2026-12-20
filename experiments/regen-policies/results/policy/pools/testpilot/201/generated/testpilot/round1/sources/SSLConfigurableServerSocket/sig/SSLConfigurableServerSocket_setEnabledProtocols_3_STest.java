package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.SSLConfigurableServerSocket;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;

/**
 * Tests for {@link SSLConfigurableServerSocket#setEnabledProtocols(String[])}.
 */
public class SSLConfigurableServerSocket_setEnabledProtocols_3_STest {

    /**
     * Verifies that {@code setEnabledProtocols} forwards the call to the underlying
     * {@link SSLServerSocket} when the delegate implements that type, and that no
     * interaction occurs when the delegate is a plain {@link ServerSocket}.
     */
    @Test
    public void testSetEnabledProtocols() throws IOException {
        // --- case 1: delegate is an SSLServerSocket (should forward) ---
        SSLServerSocket sslDelegate = Mockito.mock(SSLServerSocket.class);
        TestableSSLConfigurableServerSocket sslSocket = new TestableSSLConfigurableServerSocket(sslDelegate);
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        sslSocket.setEnabledProtocols(protocols);
        // verify that the delegate received the exact array
        Mockito.verify(sslDelegate).setEnabledProtocols(Mockito.eq(protocols));

        // --- case 2: delegate is a plain ServerSocket (no forwarding) ---
        ServerSocket plainDelegate = Mockito.mock(ServerSocket.class);
        TestableSSLConfigurableServerSocket plainSocket = new TestableSSLConfigurableServerSocket(plainDelegate);
        // reset interactions on the mock to ensure a clean slate
        Mockito.reset(plainDelegate);
        plainSocket.setEnabledProtocols(protocols);
        // there should be no interaction with a plain ServerSocket
        Mockito.verifyNoInteractions(plainDelegate);
    }

    /**
     * Simple concrete subclass exposing a constructor that accepts a {@link ServerSocket}
     * delegate. The superclass constructor is {@code protected}, so we can call it here.
     */
    private static class TestableSSLConfigurableServerSocket extends SSLConfigurableServerSocket {
        TestableSSLConfigurableServerSocket(ServerSocket delegate) throws IOException {
            super(delegate);
        }
    }
}
