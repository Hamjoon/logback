package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;
import static org.mockito.Mockito.*;

import javax.net.ssl.SSLServerSocketFactory;
import javax.net.ssl.SSLServerSocket;
import java.io.IOException;
import java.lang.reflect.Field;

/**
 * Tests {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_SDTest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // --- arrange ---------------------------------------------------------
        // Mock the underlying SSLServerSocketFactory and the SSLServerSocket it creates
        SSLServerSocketFactory mockFactory = mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSocket = mock(SSLServerSocket.class);
        when(mockFactory.createServerSocket(anyInt())).thenReturn(mockSocket);

        // Create a real instance of the class under test
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();

        // Inject the mocked SSLServerSocketFactory via reflection (field is package‑private)
        Field factoryField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("sslServerSocketFactory");
        factoryField.setAccessible(true);
        factoryField.set(factory, mockFactory);

        // Configure the factory – the fields are also package‑private, set them via reflection
        String[] protocols = new String[] { "TLSv1.2" };
        String[] cipherSuites = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        boolean needClientAuth = true;
        boolean wantClientAuth = false;

        Field protocolsField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("enabledProtocols");
        protocolsField.setAccessible(true);
        protocolsField.set(factory, protocols);

        Field cipherSuitesField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("enabledCipherSuites");
        cipherSuitesField.setAccessible(true);
        cipherSuitesField.set(factory, cipherSuites);

        Field needAuthField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("needClientAuth");
        needAuthField.setAccessible(true);
        needAuthField.setBoolean(factory, needClientAuth);

        Field wantAuthField = ConfigurableSSLServerSocketFactory.class
                .getDeclaredField("wantClientAuth");
        wantAuthField.setAccessible(true);
        wantAuthField.setBoolean(factory, wantClientAuth);

        // --- act -------------------------------------------------------------
        int testPort = 12345;
        SSLServerSocket resultSocket = (SSLServerSocket) factory.createServerSocket(testPort);

        // --- assert -----------------------------------------------------------
        // The socket returned must be the one produced by the mocked factory
        assertSame("Returned socket should be the mock created by the underlying factory",
                mockSocket, resultSocket);

        // Verify that the underlying factory was asked to create a socket for the correct port
        verify(mockFactory, times(1)).createServerSocket(eq(testPort));

        // Verify that the socket was configured with the expected values
        verify(mockSocket, times(1)).setEnabledProtocols(eq(protocols));
        verify(mockSocket, times(1)).setEnabledCipherSuites(eq(cipherSuites));
        verify(mockSocket, times(1)).setNeedClientAuth(eq(needClientAuth));
        verify(mockSocket, times(1)).setWantClientAuth(eq(wantClientAuth));
    }
}
