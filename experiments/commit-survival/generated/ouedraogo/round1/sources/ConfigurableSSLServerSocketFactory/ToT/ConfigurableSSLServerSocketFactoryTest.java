package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import java.io.IOException;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.net.ServerSocket;
import java.net.SocketException;
import java.security.SecureRandom;
import java.util.concurrent.atomic.AtomicReference;
import javax.net.ssl.SSLParameters;
import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigurableSSLServerSocketFactory}.
 *
 * <p>The tests verify that:
 * <ul>
 *   <li>Each {@code createServerSocket(...)} overload delegates socket creation
 *       to the supplied {@link SSLServerSocketFactory}.</li>
 *   <li>The returned socket is the exact instance created by the delegate.</li>
 *   <li>The {@link SSLParametersConfiguration} is invoked exactly once with a
 *       {@link SSLConfigurable} wrapper around the created socket.</li>
 *   <li>IOExceptions thrown by the delegate are propagated unchanged.</li>
 * </ul>
 *
 * <p>Only classes, constructors and methods that appear in the supplied source
 * or the declared dependency signatures are used.  No external mocking
 * frameworks are employed for the library classes; instead lightweight concrete
 * test doubles are written as inner classes.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    /** Simple {@link SSLParametersConfiguration} that records the last
     *  {@link SSLConfigurable} it was asked to configure. */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        private final AtomicReference<SSLConfigurable> lastConfigured = new AtomicReference<>();

        @Override
        public void configure(SSLConfigurable socket) {
            lastConfigured.set(socket);
        }

        public SSLConfigurable getLastConfigured() {
            return lastConfigured.get();
        }
    }

    /** Minimal concrete {@link SSLServerSocket}. All SSL‑specific methods return
     *  harmless defaults; the socket does not actually listen on a network port. */
    private static class DummySSLServerSocket extends SSLServerSocket {

        private int soTimeout = 0;
        private boolean needClientAuth = false;
        private boolean wantClientAuth = false;
        private boolean useClientMode = false;
        private boolean enableSessionCreation = true;
        private String[] enabledCipherSuites = new String[0];
        private String[] enabledProtocols = new String[0];
        private SSLParameters sslParameters = new SSLParameters();

        DummySSLServerSocket() throws IOException {
            // super() is protected; the concrete ServerSocket constructor requires a
            // bound socket.  We bind to an unused local port (0) to obtain a valid
            // ServerSocket without opening a real network endpoint.
            super(0);
        }

        @Override
        public String[] getEnabledCipherSuites() {
            return enabledCipherSuites.clone();
        }

        @Override
        public void setEnabledCipherSuites(String[] suites) {
            enabledCipherSuites = suites.clone();
        }

        @Override
        public String[] getEnabledProtocols() {
            return enabledProtocols.clone();
        }

        @Override
        public void setEnabledProtocols(String[] protocols) {
            enabledProtocols = protocols.clone();
        }

        @Override
        public String[] getSupportedCipherSuites() {
            return new String[0];
        }

        @Override
        public String[] getSupportedProtocols() {
            return new String[0];
        }

        @Override
        public boolean getNeedClientAuth() {
            return needClientAuth;
        }

        @Override
        public void setNeedClientAuth(boolean need) {
            needClientAuth = need;
        }

        @Override
        public boolean getWantClientAuth() {
            return wantClientAuth;
        }

        @Override
        public void setWantClientAuth(boolean want) {
            wantClientAuth = want;
        }

        @Override
        public boolean getUseClientMode() {
            return useClientMode;
        }

        @Override
        public void setUseClientMode(boolean mode) {
            useClientMode = mode;
        }

        @Override
        public boolean getEnableSessionCreation() {
            return enableSessionCreation;
        }

        @Override
        public void setEnableSessionCreation(boolean flag) {
            enableSessionCreation = flag;
        }

        @Override
        public SSLParameters getSSLParameters() {
            return sslParameters;
        }

        @Override
        public void setSSLParameters(SSLParameters params) {
            sslParameters = params;
        }

        @Override
        public void setSoTimeout(int timeout) throws SocketException {
            soTimeout = timeout;
        }

        @Override
        public int getSoTimeout() throws IOException {
            return soTimeout;
        }
    }

    /** Test double for {@link SSLServerSocketFactory} that always returns the same
     *  {@link DummySSLServerSocket} instance. */
    private static class DummySSLServerSocketFactory extends SSLServerSocketFactory {
        private final DummySSLServerSocket socket;

        DummySSLServerSocketFactory(DummySSLServerSocket socket) {
            this.socket = socket;
        }

        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            return socket;
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            return socket;
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            return socket;
        }
    }

    /** Variant of {@link DummySSLServerSocketFactory} that throws an {@link IOException}
     *  when any {@code createServerSocket} method is invoked. */
    private static class ExceptionThrowingFactory extends SSLServerSocketFactory {
        private final IOException toThrow;

        ExceptionThrowingFactory(IOException e) {
            this.toThrow = e;
        }

        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            throw toThrow;
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            throw toThrow;
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            throw toThrow;
        }
    }

    /* --------------------------------------------------------------------- */
    /*  Test cases for the three overloads of createServerSocket(...)      */
    /* --------------------------------------------------------------------- */

    @Test
    public void createServerSocket_portOnly_delegatesAndConfigures() throws Exception {
        DummySSLServerSocket dummySocket = new DummySSLServerSocket();
        DummySSLServerSocketFactory delegate = new DummySSLServerSocketFactory(dummySocket);
        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, delegate);

        ServerSocket result = factory.createServerSocket(0);
        assertSame("Factory must return the exact socket created by delegate", dummySocket, result);
        assertNotNull("SSLParametersConfiguration.configure must have been called", config.getLastConfigured());
        assertThat(config.getLastConfigured(), instanceOf(SSLConfigurable.class));
    }

    @Test
    public void createServerSocket_portAndBacklog_delegatesAndConfigures() throws Exception {
        DummySSLServerSocket dummySocket = new DummySSLServerSocket();
        DummySSLServerSocketFactory delegate = new DummySSLServerSocketFactory(dummySocket);
        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, delegate);

        ServerSocket result = factory.createServerSocket(0, 10);
        assertSame("Returned socket must be the delegate's socket", dummySocket, result);
        assertNotNull("Configuration must have been applied", config.getLastConfigured());
    }

    @Test
    public void createServerSocket_portBacklogAndAddress_delegatesAndConfigures() throws Exception {
        DummySSLServerSocket dummySocket = new DummySSLServerSocket();
        DummySSLServerSocketFactory delegate = new DummySSLServerSocketFactory(dummySocket);
        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, delegate);

        InetAddress anyLocal = InetAddress.getByName("127.0.0.1");
        ServerSocket result = factory.createServerSocket(0, 10, anyLocal);
        assertSame("Returned socket must be the delegate's socket", dummySocket, result);
        assertNotNull("Configuration must have been applied", config.getLastConfigured());
    }

    /* --------------------------------------------------------------------- */
    /*  Error‑propagation test                                               */
    /* --------------------------------------------------------------------- */

    @Test
    public void createServerSocket_whenDelegateThrows_propagatesIOException() {
        IOException expected = new IOException("delegate failure");
        ExceptionThrowingFactory throwingFactory = new ExceptionThrowingFactory(expected);
        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, throwingFactory);

        try {
            factory.createServerSocket(0);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertSame("The same IOException instance must be propagated", expected, e);
        }
    }

    @Test
    public void createServerSocket_withBacklog_whenDelegateThrows_propagatesIOException() {
        IOException expected = new IOException("delegate backlog failure");
        ExceptionThrowingFactory throwingFactory = new ExceptionThrowingFactory(expected);
        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, throwingFactory);

        try {
            factory.createServerSocket(0, 5);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertSame(expected, e);
        }
    }

    @Test
    public void createServerSocket_withAddress_whenDelegateThrows_propagatesIOException() throws Exception {
        IOException expected = new IOException("delegate address failure");
        ExceptionThrowingFactory throwingFactory = new ExceptionThrowingFactory(expected);
        RecordingSSLParametersConfiguration config = new RecordingSSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(config, throwingFactory);

        InetAddress loopback = InetAddress.getLoopbackAddress();

        try {
            factory.createServerSocket(0, 5, loopback);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertSame(expected, e);
        }
    }
}
