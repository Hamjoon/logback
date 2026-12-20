package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Unit tests for {@link ConfigurableSSLServerSocketFactory}.
 *
 * The tests use lightweight concrete implementations of the abstract
 * {@link SSLServerSocketFactory} and {@link SSLServerSocket} classes to avoid
 * any external dependencies.  A custom {@link SSLParametersConfiguration}
 * subclass is used to capture whether its {@code configure(..)} method has
 * been invoked.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    /**
     * A minimal {@link SSLServerSocket} implementation that does nothing but
     * allows us to verify that the same instance created by the delegate is
     * returned by the factory.
     */
    private static class DummySSLServerSocket extends SSLServerSocket {

        private boolean closed = false;

        @Override
        public void bind(java.net.SocketAddress endpoint) throws IOException {
            // no‑op
        }

        @Override
        public void bind(java.net.SocketAddress endpoint, int backlog) throws IOException {
            // no‑op
        }

        @Override
        public void close() throws IOException {
            closed = true;
        }

        @Override
        public boolean isClosed() {
            return closed;
        }

        @Override
        public java.net.InetAddress getInetAddress() {
            return null;
        }

        @Override
        public int getLocalPort() {
            return 0;
        }

        @Override
        public java.net.SocketAddress getLocalSocketAddress() {
            return null;
        }

        @Override
        public java.nio.channels.ServerSocketChannel getChannel() {
            return null;
        }

        @Override
        public java.io.InputStream getInputStream() throws IOException {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.io.OutputStream getOutputStream() throws IOException {
            throw new UnsupportedOperationException();
        }

        @Override
        public void setSoTimeout(int timeout) throws IOException {
            // no‑op
        }

        @Override
        public int getSoTimeout() throws IOException {
            return 0;
        }

        @Override
        public void setReuseAddress(boolean on) throws IOException {
            // no‑op
        }

        @Override
        public boolean getReuseAddress() throws IOException {
            return false;
        }

        @Override
        public void setReceiveBufferSize(int size) throws IOException {
            // no‑op
        }

        @Override
        public int getReceiveBufferSize() throws IOException {
            return 0;
        }

        @Override
        public java.net.Socket accept() throws IOException {
            throw new UnsupportedOperationException();
        }

        @Override
        public java.util.Set<java.net.SocketOption<?>> supportedOptions() {
            return java.util.Collections.emptySet();
        }

        // The following methods are the ones that {@link SSLParametersConfiguration}
        // may call during configuration.  They are implemented as harmless
        // no‑ops so that the test does not depend on the actual SSL implementation.
        @Override
        public void setEnabledProtocols(String[] protocols) {
            // no‑op
        }

        @Override
        public String[] getEnabledProtocols() {
            return new String[0];
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            // no‑op
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return new String[0];
        }

        @Override
        public void setNeedClientAuth(boolean need) {
            // no‑op
        }

        @Override
        public boolean getNeedClientAuth() {
            return false;
        }

        @Override
        public void setWantClientAuth(boolean want) {
            // no‑op
        }

        @Override
        public boolean getWantClientAuth() {
            return false;
        }

        @Override
        public void setUseClientMode(boolean mode) {
            // no‑op
        }

        @Override
        public boolean getUseClientMode() {
            return false;
        }

        @Override
        public void setEnableSessionCreation(boolean flag) {
            // no‑op
        }

        @Override
        public boolean getEnableSessionCreation() {
            return false;
        }
    }

    /**
     * A concrete {@link SSLServerSocketFactory} that returns a pre‑constructed
     * {@link DummySSLServerSocket}.  It also records the arguments with which
     * each overload was invoked, allowing the test to verify that the factory
     * forwards the parameters correctly.
     */
    private static class DummyFactory extends SSLServerSocketFactory {

        private final DummySSLServerSocket socket = new DummySSLServerSocket();

        // Records for verification
        int lastPort = -1;
        int lastBacklog = -1;
        InetAddress lastIfAddress = null;
        boolean overloadUsed = false; // true = three‑arg, false = others

        @Override
        public ServerSocket createServerSocket() throws IOException {
            overloadUsed = false;
            return socket;
        }

        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            overloadUsed = false;
            lastPort = port;
            return socket;
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            overloadUsed = false;
            lastPort = port;
            lastBacklog = backlog;
            return socket;
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            overloadUsed = true;
            lastPort = port;
            lastBacklog = backlog;
            lastIfAddress = ifAddress;
            return socket;
        }
    }

    /**
     * A {@link SSLParametersConfiguration} subclass that records whether its
     * {@code configure(..)} method has been called.
     */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        boolean configureCalled = false;

        @Override
        public void configure(SSLConfigurable socket) {
            configureCalled = true;
            // delegate to super would try to apply real SSL settings, which we
            // do not need for the purpose of this test.
        }
    }

    @Test
    public void testCreateServerSocket_WithThreeArguments_DelegatesAndConfigures() throws Exception {
        DummyFactory delegate = new DummyFactory();
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        InetAddress loopback = InetAddress.getLoopbackAddress();
        ServerSocket ss = factory.createServerSocket(1234, 50, loopback);

        // Verify that the socket returned is the one produced by the delegate
        assertSame("Returned socket must be the delegate's socket", delegate.socket, ss);

        // Verify that the overload with three arguments was used
        assertTrue("Three‑argument overload should have been called", delegate.overloadUsed);
        assertEquals(1234, delegate.lastPort);
        assertEquals(50, delegate.lastBacklog);
        assertEquals(loopback, delegate.lastIfAddress);

        // Verify that the SSL parameters configuration was applied
        assertTrue("SSLParametersConfiguration.configure should have been invoked", cfg.configureCalled);
    }

    @Test
    public void testCreateServerSocket_WithTwoArguments_DelegatesAndConfigures() throws Exception {
        DummyFactory delegate = new DummyFactory();
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        ServerSocket ss = factory.createServerSocket(5678, 10);

        // Same instance check
        assertSame(delegate.socket, ss);

        // Verify that the correct overload was used (three‑arg flag must be false)
        assertFalse("Three‑argument overload must not be used", delegate.overloadUsed);
        assertEquals(5678, delegate.lastPort);
        assertEquals(10, delegate.lastBacklog);

        // Verify configuration call
        assertTrue(cfg.configureCalled);
    }

    @Test
    public void testCreateServerSocket_WithOneArgument_DelegatesAndConfigures() throws Exception {
        DummyFactory delegate = new DummyFactory();
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        ServerSocket ss = factory.createServerSocket(9999);

        assertSame(delegate.socket, ss);
        assertFalse("Three‑argument overload must not be used", delegate.overloadUsed);
        assertEquals(9999, delegate.lastPort);
        // backlog stays at default (-1) because the dummy factory does not record it
        assertTrue(cfg.configureCalled);
    }
}
