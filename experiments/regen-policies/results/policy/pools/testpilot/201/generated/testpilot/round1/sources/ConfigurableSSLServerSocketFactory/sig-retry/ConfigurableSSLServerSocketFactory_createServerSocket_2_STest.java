package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import ch.qos.logback.core.net.ssl.SSLParametersConfiguration;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.ServerSocket;
import java.lang.reflect.Field;

public class ConfigurableSSLServerSocketFactory_createServerSocket_2_STest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // --- arrange ---------------------------------------------------------
        // Mock the low‑level SSLServerSocket and its factory
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        Mockito.when(mockFactory.createServerSocket(Mockito.anyInt(), Mockito.anyInt()))
               .thenReturn(mockSocket);

        // Mock an SSLContext that returns the mocked factory
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        Mockito.when(mockContext.getServerSocketFactory()).thenReturn(mockFactory);

        // Mock the SSLParametersConfiguration (its content is not used directly in this test)
        SSLParametersConfiguration mockConfig = Mockito.mock(SSLParametersConfiguration.class);

        // Create the ConfigurableSSLServerSocketFactory under test using the required constructor
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(mockConfig, mockFactory);

        // Inject the mocked SSLContext via reflection (the field is private)
        Field ctxField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("sslContext");
        ctxField.setAccessible(true);
        ctxField.set(factory, mockContext);

        // Configure the factory (also via reflection – the fields are package‑private)
        String[] protocols = new String[] { "TLSv1.2" };
        String[] ciphers   = new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" };
        boolean needAuth   = true;
        boolean wantAuth   = false;

        Field protField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("enabledProtocols");
        protField.setAccessible(true);
        protField.set(factory, protocols);

        Field cipherField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("enabledCipherSuites");
        cipherField.setAccessible(true);
        cipherField.set(factory, ciphers);

        Field needField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("needClientAuth");
        needField.setAccessible(true);
        needField.setBoolean(factory, needAuth);

        Field wantField = ConfigurableSSLServerSocketFactory.class.getDeclaredField("wantClientAuth");
        wantField.setAccessible(true);
        wantField.setBoolean(factory, wantAuth);

        // --- act -------------------------------------------------------------
        ServerSocket result = factory.createServerSocket(1234, 10);

        // --- assert ----------------------------------------------------------
        // The returned socket should be the mock we supplied
        assertSame("Factory should return the socket produced by the underlying SSLFactory",
                mockSocket, result);

        // Verify that the underlying factory was asked to create the socket with the given args
        Mockito.verify(mockFactory).createServerSocket(1234, 10);

        // Verify that the socket was configured according to the factory's settings
        Mockito.verify(mockSocket).setEnabledProtocols(protocols);
        Mockito.verify(mockSocket).setEnabledCipherSuites(ciphers);
        Mockito.verify(mockSocket).setNeedClientAuth(needAuth);
        Mockito.verify(mockSocket).setWantClientAuth(wantAuth);
    }
}
