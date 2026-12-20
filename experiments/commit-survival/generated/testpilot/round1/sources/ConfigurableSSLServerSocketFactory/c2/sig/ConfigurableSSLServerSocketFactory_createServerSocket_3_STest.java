package ch.qos.logback.core.net.ssl;

import ch.qos.logback.core.net.ssl.ConfigurableSSLServerSocketFactory;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;

import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.ServerSocket;

public class ConfigurableSSLServerSocketFactory_createServerSocket_3_STest {

    @Test
    public void testCreateServerSocket() throws Exception {
        // Arrange – mocks for the SSL infrastructure
        SSLContext mockContext = Mockito.mock(SSLContext.class);
        SSLServerSocketFactory mockFactory = Mockito.mock(SSLServerSocketFactory.class);
        SSLServerSocket mockSocket = Mockito.mock(SSLServerSocket.class);

        Mockito.when(mockContext.getServerSocketFactory()).thenReturn(mockFactory);
        Mockito.when(mockFactory.createServerSocket(Mockito.anyInt())).thenReturn(mockSocket);

        // Configure the factory under test
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory();
        factory.setSslContext(mockContext);
        factory.setEnabledProtocols(new String[] { "TLSv1.2" });
        factory.setEnabledCipherSuites(new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" });
        factory.setNeedClientAuth(true);
        factory.setWantClientAuth(false);

        // Act – create the server socket
        int port = 0; // let the OS pick a free port (the value is irrelevant for the mock)
        ServerSocket result = factory.createServerSocket(port);

        // Assert – the returned socket is the mock and configuration was applied
        assertSame("Factory should return the socket produced by the underlying SSLServerSocketFactory",
                mockSocket, result);

        // Verify protocol configuration
        ArgumentCaptor<String[]> protocolsCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(mockSocket).setEnabledProtocols(protocolsCaptor.capture());
        assertArrayEquals("Enabled protocols should match the factory configuration",
                new String[] { "TLSv1.2" }, protocolsCaptor.getValue());

        // Verify cipher suite configuration
        ArgumentCaptor<String[]> ciphersCaptor = ArgumentCaptor.forClass(String[].class);
        Mockito.verify(mockSocket).setEnabledCipherSuites(ciphersCaptor.capture());
        assertArrayEquals("Enabled cipher suites should match the factory configuration",
                new String[] { "TLS_ECDHE_RSA_WITH_AES_128_GCM_SHA256" }, ciphersCaptor.getValue());

        // Verify client‑auth flags
        Mockito.verify(mockSocket).setNeedClientAuth(true);
        Mockito.verify(mockSocket).setWantClientAuth(false);
    }
}
