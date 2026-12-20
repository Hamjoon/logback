package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import java.io.IOException;
import java.lang.reflect.Field;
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
    public void testSetEnabledProtocols() throws Exception {
        // --- case 1: delegate is an SSLServerSocket (should forward) ---
        SSLServerSocket sslDelegate = Mockito.mock(SSLServerSocket.class);
        TestableSSLConfigurableServerSocket sslSocket = new TestableSSLConfigurableServerSocket(sslDelegate);
        String[] protocols = new String[] { "TLSv1.2", "TLSv1.3" };
        sslSocket.setEnabledProtocols(protocols);
        // verify that the delegate received the exact array
        Mockito.verify(sslDelegate).setEnabledProtocols(Mockito.eq(protocols));

        // --- case 2: delegate is a plain ServerSocket (no forwarding) ---
        // we need to construct the wrapper with any SSLServerSocket (it will be replaced)
        SSLServerSocket dummySsl = Mockito.mock(SSLServerSocket.class);
        TestableSSLConfigurableServerSocket plainSocket = new TestableSSLConfigurableServerSocket(dummySsl);

        // replace the internal delegate with a plain ServerSocket mock
        ServerSocket plainDelegate = Mockito.mock(ServerSocket.class);
        setInternalDelegate(plainSocket, plainDelegate);

        // ensure the mock is clean
        Mockito.reset(plainDelegate);
        plainSocket.setEnabledProtocols(protocols);
        // there should be no interaction with a plain ServerSocket
        Mockito.verifyNoInteractions(plainDelegate);
        // also ensure the dummy SSL delegate was not used
        Mockito.verifyNoInteractions(dummySsl);
    }

    /**
     * Helper that uses reflection to replace the private {@code delegate} field
     * inside {@link SSLConfigurableServerSocket}.
     */
    private static void setInternalDelegate(SSLConfigurableServerSocket wrapper,
                                             ServerSocket newDelegate) throws Exception {
        Field delegateField = SSLConfigurableServerSocket.class.getDeclaredField("delegate");
        delegateField.setAccessible(true);
        delegateField.set(wrapper, newDelegate);
    }

    /**
     * Simple concrete subclass exposing a constructor that accepts an {@link SSLServerSocket}
     * delegate. The superclass constructor is {@code protected}, so we can call it here.
     */
    private static class TestableSSLConfigurableServerSocket extends SSLConfigurableServerSocket {
        TestableSSLConfigurableServerSocket(SSLServerSocket delegate) throws IOException {
            super(delegate);
        }
    }
}
