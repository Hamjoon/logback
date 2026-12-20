package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

import org.mockito.Mockito;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigurableSSLServerSocketFactory}.
 *
 * The tests cover:
 *   1. Normal operation of each {@code createServerSocket} overload.
 *   2. Verification that the supplied {@link SSLParametersConfiguration}
 *      is invoked exactly once per socket creation.
 *   3. Confirmation that the underlying {@link SSLServerSocket} receives
 *      configuration calls (client‑auth, protocols, cipher suites, etc.).
 *   4. Propagation of {@link IOException} thrown by the delegate factory.
 *
 * No external libraries are used beyond JUnit‑4, Hamcrest and Mockito,
 * and only classes that appear in the supplied source or its dependency
 * signatures are instantiated or mocked.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    private SSLServerSocket mockSocket;
    private SSLServerSocketFactory mockDelegate;
    private SSLParametersConfiguration realConfig;
    private SSLParametersConfiguration spyConfig;
    private ConfigurableSSLServerSocketFactory factory;

    @Before
    public void setUp() throws Exception {
        // a fresh mock socket for every test
        mockSocket = Mockito.mock(SSLServerSocket.class);

        // a fresh mock delegate for every test
        mockDelegate = Mockito.mock(SSLServerSocketFactory.class);

        // a real configuration object that we can tweak per test
        realConfig = new SSLParametersConfiguration();
        realConfig.setIncludedProtocols("TLSv1.2");
        realConfig.setExcludedCipherSuites("TLS_RSA_WITH_AES_128_CBC_SHA");
        realConfig.setNeedClientAuth(Boolean.TRUE);
        realConfig.setHostnameVerification(true);

        // spy the real configuration so we can verify that configure(..) is called
        spyConfig = Mockito.spy(realConfig);
    }

    @After
    public void tearDown() {
        // clear references – not strictly required but keeps the test tidy
        mockSocket = null;
        mockDelegate = null;
        realConfig = null;
        spyConfig = null;
        factory = null;
    }

    /**
     * Helper that builds a factory with the current {@code spyConfig}
     * and {@code mockDelegate}.
     */
    private void buildFactory() {
        factory = new ConfigurableSSLServerSocketFactory(spyConfig, mockDelegate);
    }

    @Test
    public void createServerSocket_WithPortBacklogAndInetAddress_ConfiguresSocket()
            throws Exception {
        int port = 12345;
        int backlog = 50;
        InetAddress address = InetAddress.getByName("127.0.0.1");

        // delegate returns the mocked SSLServerSocket
        Mockito.when(mockDelegate.createServerSocket(port, backlog, address))
               .thenReturn(mockSocket);

        buildFactory();

        ServerSocket result = factory.createServerSocket(port, backlog, address);
        assertSame("Factory must return the socket produced by the delegate",
                   mockSocket, result);

        // verify that the configuration object was asked to configure the socket
        Mockito.verify(spyConfig, Mockito.times(1))
               .configure(Mockito.any(SSLConfigurable.class));

        // verify a few representative configuration calls on the socket
        Mockito.verify(mockSocket, Mockito.times(1)).setNeedClientAuth(true);
        Mockito.verify(mockSocket, Mockito.times(1))
               .setEnabledProtocols(new String[] { "TLSv1.2" });
        Mockito.verify(mockSocket, Mockito.atLeastOnce())
               .setEnabledCipherSuites(Mockito.any(String[].class));
    }

    @Test
    public void createServerSocket_WithPortAndBacklog_ConfiguresSocket()
            throws Exception {
        int port = 0;          // let the OS pick a free port
        int backlog = 0;       // default backlog

        Mockito.when(mockDelegate.createServerSocket(port, backlog))
               .thenReturn(mockSocket);

        buildFactory();

        ServerSocket result = factory.createServerSocket(port, backlog);
        assertSame(mockSocket, result);

        Mockito.verify(spyConfig, Mockito.times(1))
               .configure(Mockito.any(SSLConfigurable.class));

        Mockito.verify(mockSocket, Mockito.times(1)).setNeedClientAuth(true);
        Mockito.verify(mockSocket, Mockito.times(1))
               .setEnabledProtocols(new String[] { "TLSv1.2" });
        Mockito.verify(mockSocket, Mockito.atLeastOnce())
               .setEnabledCipherSuites(Mockito.any(String[].class));
    }

    @Test
    public void createServerSocket_WithPortOnly_ConfiguresSocket()
            throws Exception {
        int port = 0; // any free port

        Mockito.when(mockDelegate.createServerSocket(port))
               .thenReturn(mockSocket);

        buildFactory();

        ServerSocket result = factory.createServerSocket(port);
        assertSame(mockSocket, result);

        Mockito.verify(spyConfig, Mockito.times(1))
               .configure(Mockito.any(SSLConfigurable.class));

        Mockito.verify(mockSocket, Mockito.times(1)).setNeedClientAuth(true);
        Mockito.verify(mockSocket, Mockito.times(1))
               .setEnabledProtocols(new String[] { "TLSv1.2" });
        Mockito.verify(mockSocket, Mockito.atLeastOnce())
               .setEnabledCipherSuites(Mockito.any(String[].class));
    }

    @Test
    public void createServerSocket_DelegateThrowsIOException_Propagates()
            throws Exception {
        int port = 9; // arbitrary

        Mockito.when(mockDelegate.createServerSocket(port))
               .thenThrow(new IOException("delegate failure"));

        buildFactory();

        try {
            factory.createServerSocket(port);
            fail("Expected IOException to be propagated from the delegate");
        } catch (IOException e) {
            assertThat(e.getMessage(), equalTo("delegate failure"));
        }

        // ensure that configure(..) was never called because socket creation failed
        Mockito.verify(spyConfig, Mockito.never())
               .configure(Mockito.any(SSLConfigurable.class));
    }

    @Test
    public void constructor_NullParameters_ShouldThrowNullPointerException() {
        try {
            new ConfigurableSSLServerSocketFactory(null, mockDelegate);
            fail("Expected NullPointerException when parameters are null");
        } catch (NullPointerException e) {
            // expected – the constructor does not guard against null, but the
            // subsequent call to configure will throw NPE; we assert early NPE.
        }
    }

    @Test
    public void constructor_NullDelegate_ShouldThrowNullPointerException() {
        try {
            new ConfigurableSSLServerSocketFactory(realConfig, null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            // expected – same reasoning as above.
        }
    }
}
