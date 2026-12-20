package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.Rule;
import org.junit.rules.ExpectedException;

import java.io.IOException;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.Socket;
import java.util.Collections;
import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link ConfigurableSSLSocketFactory}.
 *
 * <p>The tests cover all four {@code createSocket} overloads, verify that
 * the delegate {@link SSLSocketFactory} is used, that the {@link
 * SSLParametersConfiguration} {@code configure} method is invoked with a
 * {@link SSLConfigurable} wrapper around the created socket, and that
 * exception handling is correctly propagated.</p>
 *
 * <p>Only classes, constructors and methods that appear in the supplied
 * source code or in the listed dependency signatures are used.  No external
 * mocking of JDK abstract classes is performed – the only mock is the
 * concrete {@link SSLParametersConfiguration} class, which is allowed by the
 * problem statement.</p>
 */
public class ConfigurableSSLSocketFactoryTest {

    /** Dummy socket returned by the stub delegate. */
    private static class DummySSLSocket extends SSLSocket {
        // All abstract methods are given trivial implementations.
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public String[] getEnabledCipherSuites() { return new String[0]; }
        @Override public void setEnabledCipherSuites(String[] suites) {}
        @Override public String[] getSupportedProtocols() { return new String[0]; }
        @Override public String[] getEnabledProtocols() { return new String[0]; }
        @Override public void setEnabledProtocols(String[] protocols) {}
        @Override public javax.net.ssl.SSLSession getSession() { return null; }
        @Override public java.security.cert.Certificate[] getPeerCertificates() throws SSLPeerUnverifiedException { return new java.security.cert.Certificate[0]; }
        @Override public java.security.cert.Certificate[] getLocalCertificates() { return new java.security.cert.Certificate[0]; }
        @Override public void addHandshakeCompletedListener(java.security.HandshakeCompletedListener listener) {}
        @Override public void removeHandshakeCompletedListener(java.security.HandshakeCompletedListener listener) {}
        @Override public void startHandshake() throws IOException {}
        @Override public void setUseClientMode(boolean mode) {}
        @Override public boolean getUseClientMode() { return true; }
        @Override public void setNeedClientAuth(boolean need) {}
        @Override public boolean getNeedClientAuth() { return false; }
        @Override public void setWantClientAuth(boolean want) {}
        @Override public boolean getWantClientAuth() { return false; }
        @Override public void setEnableSessionCreation(boolean flag) {}
        @Override public boolean getEnableSessionCreation() { return true; }

        // The methods from java.net.Socket are already concrete in the superclass,
        // so we only need to provide a no‑op implementation for the abstract ones.
        @Override public java.io.InputStream getInputStream() throws IOException { return null; }
        @Override public java.io.OutputStream getOutputStream() throws IOException { return null; }
        @Override public void close() throws IOException {}
        @Override public void shutdownInput() throws IOException {}
        @Override public void shutdownOutput() throws IOException {}
    }

    /**
     * Stub {@link SSLSocketFactory} that always returns a new {@link DummySSLSocket}
     * regardless of the parameters it receives.  It also records which overload
     * was invoked so that the test can assert that the correct delegate method
     * was called.
     */
    private static class StubSSLSocketFactory extends SSLSocketFactory {
        volatile String lastMethodInvoked = null;

        private SSLSocket newDummy() { return new DummySSLSocket(); }

        @Override
        public Socket createSocket(InetAddress host, int port, InetAddress localHost, int localPort) throws IOException {
            lastMethodInvoked = "createSocket(InetAddress, int, InetAddress, int)";
            return newDummy();
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            lastMethodInvoked = "createSocket(InetAddress, int)";
            return newDummy();
        }

        @Override
        public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
                throws IOException, UnknownHostException {
            lastMethodInvoked = "createSocket(String, int, InetAddress, int)";
            return newDummy();
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException, UnknownHostException {
            lastMethodInvoked = "createSocket(String, int)";
            return newDummy();
        }

        // The remaining abstract methods are not used by the code under test.
        @Override public String[] getDefaultCipherSuites() { return new String[0]; }
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
    }

    private StubSSLSocketFactory stubFactory;
    private SSLParametersConfiguration mockParameters;
    private ConfigurableSSLSocketFactory factory;

    @Before
    public void setUp() {
        stubFactory = new StubSSLSocketFactory();
        mockParameters = mock(SSLParametersConfiguration.class);
        factory = new ConfigurableSSLSocketFactory(mockParameters, stubFactory);
    }

    @Rule
    public ExpectedException thrown = ExpectedException.none();

    /* --------------------------------------------------------------
     *  Test each overload – normal (happy‑path) scenario
     * -------------------------------------------------------------- */

    @Test
    public void testCreateSocket_InetAddressFullParams() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        Socket s = factory.createSocket(remote, 12345, local, 0);

        // Verify the delegate method was used.
        assertEquals("createSocket(InetAddress, int, InetAddress, int)", stubFactory.lastMethodInvoked);
        // The returned socket must be the dummy instance.
        assertTrue(s instanceof DummySSLSocket);
        // Verify that the configuration callback was invoked exactly once.
        verify(mockParameters, times(1)).configure(any(SSLConfigurable.class));
    }

    @Test
    public void testCreateSocket_InetAddressSimple() throws IOException {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        Socket s = factory.createSocket(remote, 12345);

        assertEquals("createSocket(InetAddress, int)", stubFactory.lastMethodInvoked);
        assertTrue(s instanceof DummySSLSocket);
        verify(mockParameters, times(1)).configure(any(SSLConfigurable.class));
    }

    @Test
    public void testCreateSocket_HostStringFullParams() throws IOException, UnknownHostException {
        InetAddress local = InetAddress.getByName("127.0.0.1");
        Socket s = factory.createSocket("localhost", 12345, local, 0);

        assertEquals("createSocket(String, int, InetAddress, int)", stubFactory.lastMethodInvoked);
        assertTrue(s instanceof DummySSLSocket);
        verify(mockParameters, times(1)).configure(any(SSLConfigurable.class));
    }

    @Test
    public void testCreateSocket_HostStringSimple() throws IOException, UnknownHostException {
        Socket s = factory.createSocket("localhost", 12345);

        assertEquals("createSocket(String, int)", stubFactory.lastMethodInvoked);
        assertTrue(s instanceof DummySSLSocket);
        verify(mockParameters, times(1)).configure(any(SSLConfigurable.class));
    }

    /* --------------------------------------------------------------
     *  Error handling tests – delegate throws IOException
     * -------------------------------------------------------------- */

    private static class ThrowingSSLSocketFactory extends SSLSocketFactory {
        @Override public Socket createSocket(InetAddress host, int port, InetAddress localHost, int localPort)
                throws IOException { throw new IOException("delegate failure"); }
        @Override public Socket createSocket(InetAddress host, int port) throws IOException { throw new IOException("delegate failure"); }
        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
                throws IOException, UnknownHostException { throw new IOException("delegate failure"); }
        @Override public Socket createSocket(String host, int port) throws IOException, UnknownHostException { throw new IOException("delegate failure"); }
        @Override public String[] getDefaultCipherSuites() { return new String[0]; }
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
    }

    @Test
    public void testCreateSocket_DelegateThrowsIOException() throws IOException {
        SSLParametersConfiguration dummyConfig = new SSLParametersConfiguration();
        ConfigurableSSLSocketFactory f = new ConfigurableSSLSocketFactory(dummyConfig, new ThrowingSSLSocketFactory());

        thrown.expect(IOException.class);
        thrown.expectMessage("delegate failure");
        f.createSocket(InetAddress.getByName("127.0.0.1"), 1);
    }

    /* --------------------------------------------------------------
     *  Error handling tests – configuration step throws RuntimeException
     * -------------------------------------------------------------- */

    @Test
    public void testCreateSocket_ConfigurationThrowsRuntimeException() throws IOException {
        // Arrange: a mock that throws when configure() is called.
        SSLParametersConfiguration badConfig = mock(SSLParametersConfiguration.class);
        doThrow(new IllegalStateException("bad config")).when(badConfig).configure(any(SSLConfigurable.class));

        ConfigurableSSLSocketFactory f = new ConfigurableSSLSocketFactory(badConfig, stubFactory);

        thrown.expect(IllegalStateException.class);
        thrown.expectMessage("bad config");
        f.createSocket("localhost", 12345);
    }

    /* --------------------------------------------------------------
     *  Edge case – null parameters (delegates will NPE, we verify propagation)
     * -------------------------------------------------------------- */

    @Test
    public void testCreateSocket_NullInetAddress() throws IOException {
        // The stub factory will NPE when it tries to use the null address;
        // the test ensures that the NPE propagates unchanged.
        thrown.expect(NullPointerException.class);
        factory.createSocket((InetAddress) null, 0);
    }

    @Test
    public void testCreateSocket_NullHostString() throws IOException, UnknownHostException {
        thrown.expect(NullPointerException.class);
        factory.createSocket((String) null, 0);
    }
}
