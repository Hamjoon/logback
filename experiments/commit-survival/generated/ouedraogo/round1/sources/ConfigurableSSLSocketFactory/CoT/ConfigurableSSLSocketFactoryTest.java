package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.*;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;

/**
 * Unit tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests verify that:
 * <ul>
 *   <li>Each {@code createSocket(...)} overload forwards the call to the delegate
 *       {@link SSLSocketFactory} and returns the socket created by the delegate.</li>
 *   <li>The provided {@link SSLParametersConfiguration} is invoked (its {@code configure}
 *       method is called) for every newly created socket.</li>
 *   <li>IOExceptions and UnknownHostExceptions thrown by the delegate are propagated
 *       to the caller.</li>
 * </ul>
 *
 * No external mocking frameworks are used; instead lightweight concrete test doubles
 * are provided for {@link SSLSocketFactory}, {@link SSLSocket} and {@link SSLParametersConfiguration}.
 */
public class ConfigurableSSLSocketFactoryTest {

    /**
     * Test double for {@link SSLSocketFactory}. It records the last socket it created
     * and can be configured to throw an {@link IOException} or {@link UnknownHostException}
     * for specific method calls.
     */
    private static class DummySSLSocketFactory extends SSLSocketFactory {

        private SSLSocket lastCreatedSocket;
        private boolean throwIoException = false;
        private boolean throwUnknownHostException = false;
        private String hostToTriggerUnknownHost;

        DummySSLSocketFactory() {
        }

        void setThrowIoException(boolean flag) {
            this.throwIoException = flag;
        }

        void setThrowUnknownHostException(String host) {
            this.hostToTriggerUnknownHost = host;
        }

        SSLSocket getLastCreatedSocket() {
            return lastCreatedSocket;
        }

        private SSLSocket createDummySocket() {
            return new DummySSLSocket();
        }

        @Override
        public Socket createSocket(InetAddress host, int port) throws IOException {
            if (throwIoException) {
                throw new IOException("forced IO exception");
            }
            lastCreatedSocket = (SSLSocket) createDummySocket();
            return lastCreatedSocket;
        }

        @Override
        public Socket createSocket(InetAddress address, int port,
                                   InetAddress localAddress, int localPort) throws IOException {
            if (throwIoException) {
                throw new IOException("forced IO exception");
            }
            lastCreatedSocket = (SSLSocket) createDummySocket();
            return lastCreatedSocket;
        }

        @Override
        public Socket createSocket(String host, int port) throws IOException, UnknownHostException {
            if (hostToTriggerUnknownHost != null && hostToTriggerUnknownHost.equals(host)) {
                throw new UnknownHostException("forced unknown host");
            }
            if (throwIoException) {
                throw new IOException("forced IO exception");
            }
            lastCreatedSocket = (SSLSocket) createDummySocket();
            return lastCreatedSocket;
        }

        @Override
        public Socket createSocket(String host, int port,
                                   InetAddress localHost, int localPort) throws IOException, UnknownHostException {
            if (hostToTriggerUnknownHost != null && hostToTriggerUnknownHost.equals(host)) {
                throw new UnknownHostException("forced unknown host");
            }
            if (throwIoException) {
                throw new IOException("forced IO exception");
            }
            lastCreatedSocket = (SSLSocket) createDummySocket();
            return lastCreatedSocket;
        }

        @Override
        public String[] getDefaultCipherSuites() {
            return new String[0];
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return new String[0];
        }
    }

    /**
     * Minimal concrete implementation of {@link SSLSocket}. All abstract methods
     * are stubbed; they are never exercised by the tests because the tests only
     * verify that the socket instance is returned unchanged.
     */
    private static class DummySSLSocket extends SSLSocket {

        @Override
        public String[] getSupportedCipherSuites() {
            return new String[0];
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return new String[0];
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            // no‑op
        }

        @Override
        public String[] getSupportedProtocols() {
            return new String[0];
        }

        @Override
        public String[] getEnabledProtocols() {
            return new String[0];
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            // no‑op
        }

        @Override
        public SSLParameters getSSLParameters() {
            return new SSLParameters();
        }

        @Override
        public void setSSLParameters(SSLParameters params) {
            // no‑op
        }

        // The remaining abstract methods are stubbed with simple UnsupportedOperationException.
        @Override public String[] getSupportedCipherSuites(String[] s) { throw new UnsupportedOperationException(); }
        @Override public InputStream getInputStream() throws IOException { throw new UnsupportedOperationException(); }
        @Override public OutputStream getOutputStream() throws IOException { throw new UnsupportedOperationException(); }
        @Override public void startHandshake() throws IOException { throw new UnsupportedOperationException(); }
        @Override public void setUseClientMode(boolean mode) { throw new UnsupportedOperationException(); }
        @Override public boolean getUseClientMode() { throw new UnsupportedOperationException(); }
        @Override public void setNeedClientAuth(boolean need) { throw new UnsupportedOperationException(); }
        @Override public void setWantClientAuth(boolean want) { throw new UnsupportedOperationException(); }
        @Override public boolean getNeedClientAuth() { throw new UnsupportedOperationException(); }
        @Override public boolean getWantClientAuth() { throw new UnsupportedOperationException(); }
        @Override public void setEnableSessionCreation(boolean flag) { throw new UnsupportedOperationException(); }
        @Override public boolean getEnableSessionCreation() { throw new UnsupportedOperationException(); }
        @Override public String[] getSupportedCipherSuites(String[] s) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledCipherSuites(String[] s) { throw new UnsupportedOperationException(); }
        @Override public void setEnabledCipherSuites(String[] suites, String[] s) { throw new UnsupportedOperationException(); }
        @Override public String[] getSupportedProtocols(String[] s) { throw new UnsupportedOperationException(); }
        @Override public String[] getEnabledProtocols(String[] s) { throw new UnsupportedOperationException(); }
        @Override public void setEnabledProtocols(String[] protocols, String[] s) { throw new UnsupportedOperationException(); }
        @Override public void addHandshakeCompletedListener(java.security.cert.HandshakeCompletedListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeHandshakeCompletedListener(java.security.cert.HandshakeCompletedListener listener) { throw new UnsupportedOperationException(); }
        @Override public java.security.cert.HandshakeCompletedEvent getHandshakeCompletedEvent() { throw new UnsupportedOperationException(); }
    }

    /**
     * Test double for {@link SSLParametersConfiguration}. It records whether
     * {@code configure(...)} has been invoked.
     */
    private static class TestSSLParametersConfiguration extends SSLParametersConfiguration {
        private boolean configureCalled = false;
        private SSLConfigurable receivedSocket = null;

        @Override
        public void configure(SSLConfigurable socket) {
            configureCalled = true;
            receivedSocket = socket;
        }

        boolean isConfigureCalled() {
            return configureCalled;
        }

        SSLConfigurable getReceivedSocket() {
            return receivedSocket;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Test cases for the four createSocket overloads                        */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateSocket_InetAddressAddressPortLocal() throws Exception {
        DummySSLSocketFactory delegate = new DummySSLSocketFactory();
        TestSSLParametersConfiguration config = new TestSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);

        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        Socket socket = factory.createSocket(remote, 8443, local, 0);

        assertSame("Returned socket should be the one created by the delegate",
                delegate.getLastCreatedSocket(), socket);
        assertTrue("SSLParametersConfiguration.configure should have been called",
                config.isConfigureCalled());
        assertSame("The socket passed to configure should be the same instance",
                socket, config.getReceivedSocket());
    }

    @Test
    public void testCreateSocket_InetAddressHostPort() throws Exception {
        DummySSLSocketFactory delegate = new DummySSLSocketFactory();
        TestSSLParametersConfiguration config = new TestSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);

        InetAddress host = InetAddress.getByName("127.0.0.1");
        Socket socket = factory.createSocket(host, 8443);

        assertSame(delegate.getLastCreatedSocket(), socket);
        assertTrue(config.isConfigureCalled());
        assertSame(socket, config.getReceivedSocket());
    }

    @Test
    public void testCreateSocket_StringHostPortLocal() throws Exception {
        DummySSLSocketFactory delegate = new DummySSLSocketFactory();
        TestSSLParametersConfiguration config = new TestSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);

        InetAddress local = InetAddress.getByName("127.0.0.1");
        Socket socket = factory.createSocket("localhost", 8443, local, 0);

        assertSame(delegate.getLastCreatedSocket(), socket);
        assertTrue(config.isConfigureCalled());
        assertSame(socket, config.getReceivedSocket());
    }

    @Test
    public void testCreateSocket_StringHostPort() throws Exception {
        DummySSLSocketFactory delegate = new DummySSLSocketFactory();
        TestSSLParametersConfiguration config = new TestSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);

        Socket socket = factory.createSocket("localhost", 8443);

        assertSame(delegate.getLastCreatedSocket(), socket);
        assertTrue(config.isConfigureCalled());
        assertSame(socket, config.getReceivedSocket());
    }

    /* --------------------------------------------------------------------- */
    /*  Edge‑case tests: exception propagation                                 */
    /* --------------------------------------------------------------------- */

    @Test(expected = IOException.class)
    public void testCreateSocket_IOExceptionPropagated_InetAddress() throws Exception {
        DummySSLSocketFactory delegate = new DummySSLSocketFactory();
        delegate.setThrowIoException(true);
        TestSSLParametersConfiguration config = new TestSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);
        InetAddress host = InetAddress.getByName("127.0.0.1");
        factory.createSocket(host, 8443);
        // IOException is expected, test will fail if not thrown
    }

    @Test(expected = IOException.class)
    public void testCreateSocket_IOExceptionPropagated_StringHost() throws Exception {
        DummySSLSocketFactory delegate = new DummySSLSocketFactory();
        delegate.setThrowIoException(true);
        TestSSLParametersConfiguration config = new TestSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);
        factory.createSocket("localhost", 8443);
    }

    @Test(expected = UnknownHostException.class)
    public void testCreateSocket_UnknownHostExceptionPropagated() throws Exception {
        DummySSLSocketFactory delegate = new DummySSLSocketFactory();
        delegate.setThrowUnknownHostException("nonexistent.host");
        TestSSLParametersConfiguration config = new TestSSLParametersConfiguration();

        ConfigurableSSLSocketFactory factory = new ConfigurableSSLSocketFactory(config, delegate);
        factory.createSocket("nonexistent.host", 8443);
    }

    /* --------------------------------------------------------------------- */
    /*  Additional sanity test: constructor arguments null handling          */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullParametersThrowsNPE() {
        // The class does not guard against nulls, so a NPE is expected when
        // we later try to invoke a method on a null delegate or parameters.
        new ConfigurableSSLSocketFactory(null, null);
    }
}
