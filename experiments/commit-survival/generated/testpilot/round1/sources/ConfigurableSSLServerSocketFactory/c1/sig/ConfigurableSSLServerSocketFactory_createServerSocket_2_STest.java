package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;

/**
 * Tests for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int, int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_2_STest {

    @Test
    public void testCreateServerSocket() throws IOException {
        // Arrange – mock the delegate factory and the socket it creates
        SSLServerSocketFactory mockDelegateFactory = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);
        Mockito.when(mockDelegateFactory.createServerSocket(Mockito.anyInt(), Mockito.anyInt()))
               .thenReturn(mockSocket);

        // Create the configurable factory and inject the mock delegate
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();
        // The real class provides a setter for the delegate; if it does not exist we fall back to reflection.
        try {
            factory.setDelegate(mockDelegateFactory);
        } catch (NoSuchMethodError | NoSuchMethodException e) {
            // Use reflection as a safety‑net (covers older Logback versions)
            java.lang.reflect.Field delegateField = ConfigurableSSLServerSocketFactory.class
                    .getDeclaredField("delegate");
            delegateField.setAccessible(true);
            delegateField.set(factory, mockDelegateFactory);
        }

        // Configure the factory with known values
        String[] protocols = new String[] { "TLSv1.2" };
        String[] ciphers   = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        factory.setEnabledProtocols(protocols);
        factory.setEnabledCipherSuites(ciphers);
        factory.setNeedClientAuth(true);
        factory.setWantClientAuth(false);

        // Act – create the server socket
        int testPort = 12345;
        int testBacklog = 50;
        ServerSocket result = factory.createServerSocket(testPort, testBacklog);

        // Assert – the returned socket is the mock we prepared
        assertSame("Factory should return the socket produced by the delegate", mockSocket, result);

        // Verify that the delegate was called with the correct arguments
        Mockito.verify(mockDelegateFactory).createServerSocket(testPort, testBacklog);

        // Verify that the socket was configured according to the factory settings
        Mockito.verify(mockSocket).setEnabledProtocols(protocols);
        Mockito.verify(mockSocket).setEnabledCipherSuites(ciphers);
        Mockito.verify(mockSocket).setNeedClientAuth(true);
        Mockito.verify(mockSocket).setWantClientAuth(false);
    }
}
