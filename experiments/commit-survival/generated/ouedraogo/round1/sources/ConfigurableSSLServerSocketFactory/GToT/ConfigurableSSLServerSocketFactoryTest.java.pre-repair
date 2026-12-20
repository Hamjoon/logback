/****************************************************************************************
 * Comprehensive JUnit‑4 test suite for {@link ConfigurableSSLServerSocketFactory}
 *
 * The suite verifies:
 *   1. Correct delegation to the underlying {@link SSLServerSocketFactory}.
 *   2. That the supplied {@link SSLParametersConfiguration} is invoked on every
 *      newly created socket.
 *   3. Proper handling of edge‑cases such as null arguments and I/O failures.
 *
 * The tests use only the public API supplied in the description and concrete
 * implementations created inside the test (no external mocking of library classes).
 ****************************************************************************************/

package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.util.Arrays;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

public class ConfigurableSSLServerSocketFactoryTest {

    /** -----------------------------------------------------------------------
     *  Helper: a very small concrete {@link SSLServerSocket} implementation.
     *  It records the values passed to the configuration methods so that the
     *  tests can assert that {@link SSLParametersConfiguration} really
     *  touched the socket.
     *  ---------------------------------------------------------------------*/
    private static class DummySSLServerSocket extends SSLServerSocket {

        private String[] enabledCipherSuites = new String[0];
        private String[] enabledProtocols = new String[0];
        private boolean needClientAuth;
        private boolean wantClientAuth;
        private boolean useClientMode;
        private boolean enableSessionCreation;
        private javax.net.ssl.SSLParameters sslParameters;

        // --------------------------------------------------------------------
        // ServerSocket abstract methods – they are not used by the class under
        // test, so simple delegations to the super implementation are sufficient.
        // --------------------------------------------------------------------
        @Override public void bind(java.net.SocketAddress endpoint) throws IOException { super.bind(endpoint); }
        @Override public void bind(java.net.SocketAddress endpoint, int backlog) throws IOException { super.bind(endpoint, backlog); }
        @Override public java.net.InetAddress getInetAddress() { return super.getInetAddress(); }
        @Override public int getLocalPort() { return super.getLocalPort(); }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return super.getLocalSocketAddress(); }
        @Override public java.net.Socket accept() throws IOException { throw new UnsupportedOperationException("Dummy socket does not accept connections"); }
        @Override public java.io.InputStream getInputStream() throws IOException { throw new UnsupportedOperationException(); }
        @Override public java.io.OutputStream getOutputStream() throws IOException { throw new UnsupportedOperationException(); }
        @Override public void setSoTimeout(int timeout) throws java.net.SocketException { super.setSoTimeout(timeout); }
        @Override public int getSoTimeout() throws java.net.SocketException { return super.getSoTimeout(); }
        @Override public void setReuseAddress(boolean on) throws java.net.SocketException { super.setReuseAddress(on); }
        @Override public boolean getReuseAddress() throws java.net.SocketException { return super.getReuseAddress(); }
        @Override public void close() throws IOException { super.close(); }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return super.getRemoteSocketAddress(); }
        @Override public boolean isBound() { return super.isBound(); }
        @Override public boolean isClosed() { return super.isClosed(); }

        // --------------------------------------------------------------------
        // SSLServerSocket abstract methods – we simply store the values.
        // --------------------------------------------------------------------
        @Override public String[] getEnabledCipherSuites() { return enabledCipherSuites.clone(); }
        @Override public void setEnabledCipherSuites(String[] suites) { this.enabledCipherSuites = suites.clone(); }
        @Override public String[] getEnabledProtocols() { return enabledProtocols.clone(); }
        @Override public void setEnabledProtocols(String[] protocols) { this.enabledProtocols = protocols.clone(); }
        @Override public boolean getNeedClientAuth() { return needClientAuth; }
        @Override public void setNeedClientAuth(boolean need) { this.needClientAuth = need; }
        @Override public boolean getWantClientAuth() { return wantClientAuth; }
        @Override public void setWantClientAuth(boolean want) { this.wantClientAuth = want; }
        @Override public boolean getUseClientMode() { return useClientMode; }
        @Override public void setUseClientMode(boolean mode) { this.useClientMode = mode; }
        @Override public boolean getEnableSessionCreation() { return enableSessionCreation; }
        @Override public void setEnableSessionCreation(boolean flag) { this.enableSessionCreation = flag; }
        @Override public javax.net.ssl.SSLParameters getSSLParameters() { return sslParameters; }
        @Override public void setSSLParameters(javax.net.ssl.SSLParameters params) { this.sslParameters = params; }
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public String[] getSupportedProtocols() { return new String[0]; }
        @Override public javax.net.ssl.SSLParameters getSupportedSSLParameters() { return null; }
    }

    /** -----------------------------------------------------------------------
     *  Helper: a minimal {@link SSLServerSocketFactory} that always returns a
     *  fresh {@link DummySSLServerSocket}.  The factory records the arguments
     *  it received so that the tests can verify delegation.
     *  --------------------------------------------------------------------*/
    private static class DummySSLServerSocketFactory extends SSLServerSocketFactory {
        int lastPort = -1;
        int lastBacklog = -1;
        InetAddress lastAddress = null;

        @Override public ServerSocket createServerSocket(int port) throws IOException {
            lastPort = port;
            return new DummySSLServerSocket();
        }

        @Override public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            lastPort = port;
            lastBacklog = backlog;
            return new DummySSLServerSocket();
        }

        @Override public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            lastPort = port;
            lastBacklog = backlog;
            lastAddress = ifAddress;
            return new DummySSLServerSocket();
        }
    }

    /** -----------------------------------------------------------------------
     *  Helper: a thin subclass of {@link SSLParametersConfiguration} that
     *  records whether {@code configure(..)} was invoked and on which socket.
     *  --------------------------------------------------------------------*/
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        boolean configureCalled = false;
        SSLConfigurable configurablePassed = null;

        @Override public void configure(SSLConfigurable socket) {
            configureCalled = true;
            configurablePassed = socket;
            // For the purpose of the test we also set a couple of concrete
            // parameters so that we can later check they were really applied.
            // The real implementation would copy the internal fields into the
            // socket; we mimic that behaviour manually.
            if (socket instanceof SSLConfigurableServerSocket) {
                SSLConfigurableServerSocket css = (SSLConfigurableServerSocket) socket;
                // Example: enable only TLSv1.2
                css.setEnabledProtocols(new String[]{"TLSv1.2"});
                // Example: request client authentication
                css.setNeedClientAuth(true);
            }
        }
    }

    private DummySSLServerSocketFactory delegateFactory;
    private RecordingSSLParametersConfiguration parameters;
    private ConfigurableSSLServerSocketFactory factory;

    @Before
    public void setUp() {
        delegateFactory = new DummySSLServerSocketFactory();
        parameters = new RecordingSSLParametersConfiguration();
        factory = new ConfigurableSSLServerSocketFactory(parameters, delegateFactory);
    }

    /** -----------------------------------------------------------------------
     *  1️⃣  Verify the three overloads of {@code createServerSocket(...)} delegate
     *      correctly and invoke the configuration step.
     *  --------------------------------------------------------------------*/
    @Test
    public void testCreateServerSocket_WithPortBacklogAndAddress() throws Exception {
        int port = 0;               // 0 => let the OS pick a free port
        int backlog = 5;
        InetAddress address = null; // null means bind to all local interfaces

        ServerSocket ss = factory.createServerSocket(port, backlog, address);
        assertThat(ss, instanceOf(DummySSLServerSocket.class));
        assertTrue(parameters.configureCalled);
        assertSame(ss, ((SSLConfigurableServerSocket) parameters.configurablePassed).getServerSocket());

        // Verify that the delegate received the exact arguments
        assertEquals(port, delegateFactory.lastPort);
        assertEquals(backlog, delegateFactory.lastBacklog);
        assertNull(delegateFactory.lastAddress);

        // Verify that the dummy socket received the configuration values we set
        DummySSLServerSocket dss = (DummySSLServerSocket) ss;
        assertArrayEquals(new String[]{"TLSv1.2"}, dss.getEnabledProtocols());
        assertTrue(dss.getNeedClientAuth());
    }

    @Test
    public void testCreateServerSocket_WithPortAndBacklog() throws Exception {
        int port = 12345;
        int backlog = 10;

        ServerSocket ss = factory.createServerSocket(port, backlog);
        assertThat(ss, instanceOf(DummySSLServerSocket.class));
        assertTrue(parameters.configureCalled);
        assertEquals(port, delegateFactory.lastPort);
        assertEquals(backlog, delegateFactory.lastBacklog);
    }

    @Test
    public void testCreateServerSocket_WithOnlyPort() throws Exception {
        int port = 54321;

        ServerSocket ss = factory.createServerSocket(port);
        assertThat(ss, instanceOf(DummySSLServerSocket.class));
        assertTrue(parameters.configureCalled);
        assertEquals(port, delegateFactory.lastPort);
    }

    /** -----------------------------------------------------------------------
     *  2️⃣  Edge case – the delegate factory is {@code null}.  The constructor
     *      itself does not throw, but any call to the creation methods must
     *      result in a {@link NullPointerException}.
     *  --------------------------------------------------------------------*/
    @Test(expected = NullPointerException.class)
    public void testCreateServerSocket_NullDelegate_ThrowsNPE() throws Exception {
        ConfigurableSSLServerSocketFactory nullDelegateFactory =
                new ConfigurableSSLServerSocketFactory(parameters, null);
        nullDelegateFactory.createServerSocket(0);
    }

    /** -----------------------------------------------------------------------
     *  3️⃣  Edge case – the underlying delegate throws an {@link IOException}.
     *      The factory must propagate the exception unchanged.
     *  --------------------------------------------------------------------*/
    @Test
    public void testCreateServerSocket_DelegateThrowsIOException() {
        SSLServerSocketFactory throwingFactory = new SSLServerSocketFactory() {
            @Override public ServerSocket createServerSocket(int port) throws IOException {
                throw new IOException("simulated I/O failure");
            }
            @Override public ServerSocket createServerSocket(int port, int backlog) throws IOException {
                throw new IOException("simulated I/O failure");
            }
            @Override public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
                throw new IOException("simulated I/O failure");
            }
        };

        ConfigurableSSLServerSocketFactory f = new ConfigurableSSLServerSocketFactory(parameters, throwingFactory);
        try {
            f.createServerSocket(0);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertThat(e.getMessage(), containsString("simulated I/O failure"));
        }
    }

    /** -----------------------------------------------------------------------
     *  4️⃣  Verify that the factory does **not** alter a socket when the
     *      {@link SSLParametersConfiguration} does nothing (i.e. the default
     *      configuration).  This confirms that the factory simply forwards
     *      the socket when no parameters are set.
     *  --------------------------------------------------------------------*/
    @Test
    public void testCreateServerSocket_WithEmptyConfiguration() throws Exception {
        // Use a fresh configuration that does not override anything
        SSLParametersConfiguration emptyConfig = new SSLParametersConfiguration();
        ConfigurableSSLServerSocketFactory f = new ConfigurableSSLServerSocketFactory(emptyConfig, delegateFactory);

        ServerSocket ss = f.createServerSocket(0);
        assertThat(ss, instanceOf(DummySSLServerSocket.class));

        DummySSLServerSocket dss = (DummySSLServerSocket) ss;
        // The dummy socket starts with empty arrays – they should stay untouched
        assertArrayEquals(new String[0], dss.getEnabledProtocols());
        assertArrayEquals(new String[0], dss.getEnabledCipherSuites());
    }

    /** -----------------------------------------------------------------------
     *  5️⃣  Verify that multiple successive socket creations each trigger a
     *      separate configuration call (the factory must not cache state).
     *  --------------------------------------------------------------------*/
    @Test
    public void testMultipleCreateCalls_ConfigurationInvokedEachTime() throws Exception {
        parameters.configureCalled = false; // reset

        factory.createServerSocket(0);
        assertTrue("first call should configure", parameters.configureCalled);
        parameters.configureCalled = false;

        factory.createServerSocket(0, 1);
        assertTrue("second call should configure", parameters.configureCalled);
        parameters.configureCalled = false;

        factory.createServerSocket(0, 1, null);
        assertTrue("third call should configure", parameters.configureCalled);
    }
}
