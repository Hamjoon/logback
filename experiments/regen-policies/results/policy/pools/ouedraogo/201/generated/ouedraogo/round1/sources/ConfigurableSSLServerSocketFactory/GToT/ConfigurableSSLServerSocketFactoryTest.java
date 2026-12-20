package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigurableSSLServerSocketFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>All public {@code createServerSocket(...)} overloads.</li>
 *   <li>Verification that the {@link SSLParametersConfiguration} is invoked for every socket created.</li>
 *   <li>Propagation of {@link IOException} from the delegate factory.</li>
 *   <li>Behaviour when {@code null} arguments are supplied to the constructor.</li>
 *   <li>Class‑cast failure when the delegate returns a non‑SSL socket.</li>
 * </ul>
 *
 * No external mocking frameworks are used – the test creates concrete helper
 * classes that extend the abstract JDK classes required by the production code.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    /* --------------------------------------------------------------------- */
    /* Helper types used by the test suite                                    */
    /* --------------------------------------------------------------------- */

    /**
     * Minimal concrete {@link SSLServerSocket}.  All abstract methods are
     * implemented with no‑op behaviour because the test only needs an instance
     * that can be returned by the delegate factory.
     */
    private static class DummySSLServerSocket extends SSLServerSocket {

        @Override public void bind(java.net.SocketAddress endpoint, int backlog) {}
        @Override public void bind(java.net.SocketAddress endpoint) {}
        @Override public void close() {}
        @Override public java.net.InetAddress getInetAddress() { return null; }
        @Override public int getLocalPort() { return 0; }
        @Override public java.net.SocketAddress getLocalSocketAddress() { return null; }
        @Override public java.net.SocketAddress getRemoteSocketAddress() { return null; }
        @Override public java.net.SocketChannel getChannel() { return null; }
        @Override public void setSoTimeout(int timeout) {}
        @Override public int getSoTimeout() { return 0; }
        @Override public void setReuseAddress(boolean on) {}
        @Override public boolean getReuseAddress() { return false; }
        @Override public void setReceiveBufferSize(int size) {}
        @Override public int getReceiveBufferSize() { return 0; }
        @Override public void setPerformancePreferences(int connectionTime, int latency, int bandwidth) {}

        // SSLServerSocket abstract API
        @Override public String[] getEnabledCipherSuites() { return new String[0]; }
        @Override public void setEnabledCipherSuites(String[] suites) {}
        @Override public String[] getEnabledProtocols() { return new String[0]; }
        @Override public void setEnabledProtocols(String[] protocols) {}
        @Override public boolean getEnableSessionCreation() { return true; }
        @Override public void setEnableSessionCreation(boolean flag) {}
        @Override public String[] getSupportedCipherSuites() { return new String[0]; }
        @Override public String[] getSupportedProtocols() { return new String[0]; }
        @Override public boolean getNeedClientAuth() { return false; }
        @Override public void setNeedClientAuth(boolean need) {}
        @Override public boolean getWantClientAuth() { return false; }
        @Override public void setWantClientAuth(boolean want) {}
        @Override public void setUseClientMode(boolean mode) {}
        @Override public boolean getUseClientMode() { return false; }
        @Override public void setHandshakeApplicationProtocolSelector(
                java.util.function.BiFunction<SSLServerSocket, java.util.List<String>, String> selector) {}
        @Override public java.util.function.BiFunction<SSLServerSocket, java.util.List<String>, String>
                getHandshakeApplicationProtocolSelector() { return null; }
        @Override public void setApplicationProtocols(String[] protocols) {}
        @Override public String getApplicationProtocol() { return null; }
    }

    /**
     * Simple {@link SSLServerSocketFactory} implementation that either:
     * <ul>
     *   <li>returns a pre‑constructed {@link SSLServerSocket}, or</li>
     *   <li>throws a supplied {@link IOException} to simulate failure.</li>
     * </ul>
     */
    private static class DummySSLServerSocketFactory extends SSLServerSocketFactory {

        private final ServerSocket socketToReturn;
        private final IOException exceptionToThrow;

        DummySSLServerSocketFactory(ServerSocket socket) {
            this.socketToReturn = socket;
            this.exceptionToThrow = null;
        }

        DummySSLServerSocketFactory(IOException ex) {
            this.socketToReturn = null;
            this.exceptionToThrow = ex;
        }

        @Override public ServerSocket createServerSocket(int port) throws IOException {
            return create();
        }

        @Override public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            return create();
        }

        @Override public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            return create();
        }

        @Override public ServerSocket createServerSocket() throws IOException {
            return create();
        }

        private ServerSocket create() throws IOException {
            if (exceptionToThrow != null) {
                throw exceptionToThrow;
            }
            return socketToReturn;
        }
    }

    /**
     * Subclass of {@link SSLParametersConfiguration} that records whether
     * {@link #configure(SSLConfigurable)} has been invoked and on which socket.
     */
    private static class TrackingSSLParametersConfiguration extends SSLParametersConfiguration {
        boolean configureCalled = false;
        SSLConfigurable configuredSocket = null;

        @Override public void configure(SSLConfigurable socket) {
            configureCalled = true;
            configuredSocket = socket;
        }
    }

    /* --------------------------------------------------------------------- */
    /* Test cases                                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testCreateServerSocket_WithPortBacklogAndAddress_InvokesConfigure() throws Exception {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        DummySSLServerSocketFactory delegate = new DummySSLServerSocketFactory(dummy);
        TrackingSSLParametersConfiguration config = new TrackingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, delegate);

        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        ServerSocket result = factory.createServerSocket(0, 10, localhost);

        assertSame("Factory must return the socket produced by the delegate",
                dummy, result);
        assertTrue("SSLParametersConfiguration.configure should have been called",
                config.configureCalled);
        assertNotNull("Configured socket must be supplied to configure()", config.configuredSocket);
    }

    @Test
    public void testCreateServerSocket_WithPortAndBacklog_InvokesConfigure() throws Exception {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        DummySSLServerSocketFactory delegate = new DummySSLServerSocketFactory(dummy);
        TrackingSSLParametersConfiguration config = new TrackingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, delegate);

        ServerSocket result = factory.createServerSocket(0, 5);

        assertSame(dummy, result);
        assertTrue(config.configureCalled);
    }

    @Test
    public void testCreateServerSocket_WithPortOnly_InvokesConfigure() throws Exception {
        DummySSLServerSocket dummy = new DummySSLServerSocket();
        DummySSLServerSocketFactory delegate = new DummySSLServerSocketFactory(dummy);
        TrackingSSLParametersConfiguration config = new TrackingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, delegate);

        ServerSocket result = factory.createServerSocket(0);

        assertSame(dummy, result);
        assertTrue(config.configureCalled);
    }

    @Test(expected = IOException.class)
    public void testCreateServerSocket_DelegateThrowsIOException_IsPropagated() throws Exception {
        IOException ioEx = new IOException("delegate failure");
        DummySSLServerSocketFactory delegate = new DummySSLServerSocketFactory(ioEx);
        TrackingSSLParametersConfiguration config = new TrackingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, delegate);

        // any overload – we use the simplest one
        factory.createServerSocket(0);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullParameters_ThrowsNPE() {
        DummySSLServerSocketFactory delegate = new DummySSLServerSocketFactory(new DummySSLServerSocket());
        new ConfigurableSSLServerSocketFactory(null, delegate);
    }

    @Test(expected = NullPointerException.class)
    public void testConstructor_NullDelegate_ThrowsNPE() {
        TrackingSSLParametersConfiguration config = new TrackingSSLParametersConfiguration();
        new ConfigurableSSLServerSocketFactory(config, null);
    }

    @Test(expected = ClassCastException.class)
    public void testDelegateReturnsNonSSLServerSocket_ResultsInClassCastException() throws Exception {
        // delegate returns a plain ServerSocket (not SSLServerSocket)
        SSLServerSocketFactory delegate = new SSLServerSocketFactory() {
            @Override public ServerSocket createServerSocket(int port) throws IOException {
                return new ServerSocket(); // plain ServerSocket
            }
            @Override public ServerSocket createServerSocket(int port, int backlog) throws IOException {
                return new ServerSocket();
            }
            @Override public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
                return new ServerSocket();
            }
            @Override public ServerSocket createServerSocket() throws IOException {
                return new ServerSocket();
            }
        };

        TrackingSSLParametersConfiguration config = new TrackingSSLParametersConfiguration();
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, delegate);

        // The cast to SSLServerSocket inside the factory will fail
        factory.createServerSocket(0);
    }
}
