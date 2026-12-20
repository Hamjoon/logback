package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.net.ServerSocket;

/**
 * Fixed test for {@link ConfigurableSSLServerSocketFactory#createServerSocket(int)}.
 *
 * The original test tried to use a no‑arg constructor and setter methods that do not
 * exist in the current Logback implementation.  The real class requires an
 * {@link SSLParametersConfiguration} instance and a delegate {@link SSLServerSocketFactory}
 * to be supplied via its constructor.  This test now builds the required configuration
 * object, passes a mocked delegate, and verifies that the resulting socket receives the
 * expected configuration calls.
 */
public class ConfigurableSSLServerSocketFactory_createServerSocket_3_STest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // --------------------------------------------------------------------
        // Arrange – mocks for the SSL infrastructure
        // --------------------------------------------------------------------
        SSLServerSocketFactory mockDelegate = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);

        // The delegate will return our mocked socket when asked to create one.
        Mockito.when(mockDelegate.createServerSocket(Mockito.anyInt()))
               .thenReturn(mockSocket);

        // Build the SSL parameters configuration that the factory should apply.
        SSLParametersConfiguration sslConfig = new SSLParametersConfiguration();
        sslConfig.setEnabledProtocols(new String[] { "TLSv1.2" });
        sslConfig.setEnabledCipherSuites(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        sslConfig.setNeedClientAuth(true);
        sslConfig.setWantClientAuth(false);

        // Create the factory under test with the configuration and the mocked delegate.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(sslConfig, mockDelegate);

        // --------------------------------------------------------------------
        // Act – create the server socket
        // --------------------------------------------------------------------
        int port = 0; // value is irrelevant because the delegate is mocked
        ServerSocket result = factory.createServerSocket(port);

        // --------------------------------------------------------------------
        // Assert – the returned socket is the mock and configuration was applied
        // --------------------------------------------------------------------
        assertSame("Factory should return the socket produced by the underlying SSLServerSocketFactory",
                mockSocket, result);

        // Verify that the factory applied the protocol configuration.
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(mockSocket).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals("Enabled protocols should match the factory configuration",
                new String[] { "TLSv1.2" }, protocolsCaptor.getValue());

        // Verify that the factory applied the cipher suite configuration.
        ArgumentCaptor<String[]> ciphersCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(mockSocket).setEnabledCipherSuites(ciphersCaptor.capture());
        assertArrayEquals("Enabled cipher suites should match the factory configuration",
                new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" }, ciphersCaptor.getValue());

        // Verify client‑auth flags.
        Mockito.verify(mockSocket).setNeedClientAuth(true);
        Mockito.verify(mockSocket).setWantClientAuth(false);
    }
}
