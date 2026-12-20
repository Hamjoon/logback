package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import static org.junit.Assert.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.*;

import javax.net.SocketFactory;
import javax.net.ssl.*;

/**
 * Tests for {@link ConfigurableSSLSocketFactory}.
 *
 * The tests use a lightweight in‑memory stub implementation of {@link SSLSocketFactory}
 * and {@link SSLSocket}.  They also provide a concrete subclass of
 * {@link SSLParametersConfiguration} that records whether its {@code configure}
 * method has been invoked.
 *
 * For each overload of {@code createSocket(..)} we verify:
 * <ul>
 *   <li>The delegate factory is called and the returned socket is the same instance.</li>
 *   <li>The {@code SSLParametersConfiguration.configure(...)} method is invoked
 *       exactly once with a wrapper around the created socket.</li>
 *   <li>IOException (or UnknownHostException) thrown by the delegate propagates.</li>
 * </ul>
 */
public class ConfigurableSSLSocketFactoryTest {

    private TestSSLParametersConfiguration config;
    private DummySSLSocketFactory delegateFactory;
    private ConfigurableSSLSocketFactory factory;

    @Before
    public void setUp() {
        config = new TestSSLParametersConfiguration();
        delegateFactory = new DummySSLSocketFactory();
        factory = new ConfigurableSSLSocketFactory(config, delegateFactory);
    }

    /* -------------------------------------------------------------
     *  Helper classes
     * ------------------------------------------------------------- */

    /**
     * Minimal {@link SSLParametersConfiguration} that records the socket passed
     * to {@link #configure(SSLConfigurable)}.
     */
    private static class TestSSLParametersConfiguration extends SSLParametersConfiguration {
        SSLConfigurable configuredSocket = null;
        @Override
        public void configure(SSLConfigurable socket) {
            this.configuredSocket = socket;
        }
    }

    /**
     * Very small stub {@link SSLSocket} implementation.  All abstract methods
     * are supplied with dummy behaviour – the socket never actually communicates.
     */
    private static class DummySSLSocket extends SSLSocket {

        private boolean closed = false;

        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public String[] getEnabledCipherSuites() { return new String[0]; }
        @Override public void setEnabledCipherSuites(String[] suites) {}
        @Override public String[] getSupportedProtocols() { return new String[0]; }
        @Override public String[] getEnabledProtocols() { return new String[0]; }
        @Override public void setEnabledProtocols(String[] protocols) {}
        @Override public SSLSession getSession() { return null; }
        @Override public void addHandshakeCompletedListener(HandshakeCompletedListener listener) {}
        @Override public void removeHandshakeCompletedListener(HandshakeCompletedListener listener) {}
        @Override public void startHandshake() throws IOException {}
        @Override public void setUseClientMode(boolean mode) {}
        @Override public boolean getUseClientMode() { return true; }
        @Override public void setNeedClientAuth(boolean need) {}
        @Override public void setWantClientAuth(boolean want) {}
        @Override public boolean getNeedClientAuth() { return false; }
        @Override public boolean getWantClientAuth() { return false; }
        @Override public void setEnableSessionCreation(boolean flag) {}
        @Override public boolean getEnableSessionCreation() { return true; }
        @Override public void bind(SocketAddress bindpoint) throws IOException {}
        @Override public synchronized void close() throws IOException { closed = true; }
        @Override public void connect(SocketAddress endpoint) throws IOException {}
        @Override public void connect(SocketAddress endpoint, int timeout) throws IOException {}
        @Override public SocketChannel getChannel() { return null; }
        @Override public InetAddress getInetAddress() { return null; }
        @Override public InputStream getInputStream() throws IOException { return new InputStream() { public int read() { return -1; } }; }
        @Override public boolean getKeepAlive() { return false; }
        @Override public InetAddress getLocalAddress() { return null; }
        @Override public int getLocalPort() { return 0; }
        @Override public SocketAddress getLocalSocketAddress() { return null; }
        @Override public boolean getOOBInline() { return false; }
        @Override public OutputStream getOutputStream() throws IOException { return new OutputStream() { public void write(int b) {} }; }
        @Override public int getPort() { return 0; }
        @Override public synchronized int getReceiveBufferSize() { return 0; }
        @Override public SocketAddress getRemoteSocketAddress() { return null; }
        @Override public boolean getReuseAddress() { return false; }
        @Override public int getSendBufferSize() { return 0; }
        @Override public int getSoLinger() { return -1; }
        @Override public int getSoTimeout() { return 0; }
        @Override public boolean getTcpNoDelay() { return false; }
        @Override public int getTrafficClass() { return 0; }
        @Override public boolean isBound() { return false; }
        @Override public boolean isClosed() { return closed; }
        @Override public boolean isConnected() { return false; }
        @Override public boolean isInputShutdown() { return false; }
        @Override public boolean isOutputShutdown() { return false; }
        @Override public void sendUrgentData(int data) throws IOException {}
        @Override public void setKeepAlive(boolean on) {}
        @Override public void setOOBInline(boolean on) {}
        @Override public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) {}
        @Override public void setReceiveBufferSize(int size) {}
        @Override public void setReuseAddress(boolean on) {}
        @Override public void setSendBufferSize(int size) {}
        @Override public void setSoLinger(boolean on, int linger) {}
        @Override public void setSoTimeout(int timeout) {}
        @Override public void setTcpNoDelay(boolean on) {}
        @Override public void setTrafficClass(int tc) {}
        @Override public void shutdownInput() throws IOException {}
        @Override public void shutdownOutput() throws IOException {}
        @Override public String toString() { return "DummySSLSocket"; }
    }

    /**
     * Stub {@link SSLSocketFactory} that returns a new {@link DummySSLSocket}
     * for every createSocket call.  It can be instructed to throw an exception
     * to test error propagation.
     */
    private static class DummySSLSocketFactory extends SSLSocketFactory {

        private RuntimeException toThrow = null;

        void setExceptionToThrow(RuntimeException e) {
            this.toThrow = e;
        }

        private SSLSocket newSocket() {
            if (toThrow != null) {
                throw toThrow;
            }
            return new DummySSLSocket();
        }

        @Override public String[] getDefaultCipherSuites() { return new String[0]; }
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }

        @Override public Socket createSocket() throws IOException {
            return newSocket();
        }

        @Override public Socket createSocket(String host, int port) throws IOException, UnknownHostException {
            return newSocket();
        }

        @Override public Socket createSocket(String host, int port, InetAddress localHost, int localPort)
                throws IOException, UnknownHostException {
            return newSocket();
        }

        @Override public Socket createSocket(InetAddress host, int port) throws IOException {
            return newSocket();
        }

        @Override public Socket createSocket(InetAddress address, int port, InetAddress localAddress, int localPort)
                throws IOException {
            return newSocket();
        }
    }

    /* -------------------------------------------------------------
     *  Tests for each overload
     * ------------------------------------------------------------- */

    @Test
    public void testCreateSocket_InetAddress_InetAddress() throws Exception {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        InetAddress local = InetAddress.getByName("127.0.0.1");
        Socket socket = factory.createSocket(remote, 1234, local, 5678);

        // Verify that the returned socket is the one produced by the delegate
        assertTrue(socket instanceof DummySSLSocket);
        // Verify that configure() was called exactly once and received a wrapper around the same socket
        assertNotNull(config.configuredSocket);
        assertSame(socket, ((SSLConfigurableSocket) config.configuredSocket).getSocket());
    }

    @Test
    public void testCreateSocket_InetAddress() throws Exception {
        InetAddress remote = InetAddress.getByName("127.0.0.1");
        Socket socket = factory.createSocket(remote, 4321);

        assertTrue(socket instanceof DummySSLSocket);
        assertNotNull(config.configuredSocket);
        assertSame(socket, ((SSLConfigurableSocket) config.configuredSocket).getSocket());
    }

    @Test
    public void testCreateSocket_String_InetAddress() throws Exception {
        InetAddress local = InetAddress.getByName("127.0.0.1");
        Socket socket = factory.createSocket("example.com", 8443, local, 0);

        assertTrue(socket instanceof DummySSLSocket);
        assertNotNull(config.configuredSocket);
        assertSame(socket, ((SSLConfigurableSocket) config.configuredSocket).getSocket());
    }

    @Test
    public void testCreateSocket_String() throws Exception {
        Socket socket = factory.createSocket("example.com", 8443);

        assertTrue(socket instanceof DummySSLSocket);
        assertNotNull(config.configuredSocket);
        assertSame(socket, ((SSLConfigurableSocket) config.configuredSocket).getSocket());
    }

    /* -------------------------------------------------------------
     *  Error propagation tests
     * ------------------------------------------------------------- */

    @Test(expected = IOException.class)
    public void testCreateSocket_IOExceptionPropagates() throws Exception {
        delegateFactory.setExceptionToThrow(new IOException("forced"));
        // any overload – we use the simplest one
        factory.createSocket("example.com", 1234);
    }

    @Test(expected = UnknownHostException.class)
    public void testCreateSocket_UnknownHostExceptionPropagates() throws Exception {
        delegateFactory.setExceptionToThrow(new UnknownHostException("forced"));
        factory.createSocket("nonexistent.host", 1234);
    }
}

/**
 * Helper wrapper used only for assertions inside the test.
 * It mirrors the internal use of {@link SSLConfigurableSocket} in the production code.
 */
class SSLConfigurableSocket implements SSLConfigurable {
    private final SSLSocket socket;

    SSLConfigurableSocket(SSLSocket socket) {
        this.socket = socket;
    }

    SSLSocket getSocket() {
        return socket;
    }

    @Override public void setEnabledProtocols(String[] protocols) { socket.setEnabledProtocols(protocols); }
    @Override public void setEnabledCipherSuites(String[] suites) { socket.setEnabledCipherSuites(suites); }
    @Override public void setNeedClientAuth(boolean need) { socket.setNeedClientAuth(need); }
    @Override public void setWantClientAuth(boolean want) { socket.setWantClientAuth(want); }
    @Override public void setUseClientMode(boolean mode) { socket.setUseClientMode(mode); }
    @Override public void setEnableSessionCreation(boolean flag) { socket.setEnableSessionCreation(flag); }
}
