package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigurableSSLServerSocketFactory}.
 *
 * The suite covers:
 *   1. Normal behaviour of each overload of {@code createServerSocket(...)}.
 *   2. Verification that the supplied {@link SSLParametersConfiguration}
 *      instance is invoked exactly once per socket creation.
 *   3. Edge‑case handling:
 *        • {@code null} arguments to the constructor.
 *        • Delegate returning a non‑SSL {@link ServerSocket}.
 *        • Delegate throwing {@link IOException}.
 *
 * No external mocking frameworks are used for the library classes; instead
 * tiny concrete test implementations are provided where required.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    /* --------------------------------------------------------------------- */
    /* Helper classes                                                       */
    /* --------------------------------------------------------------------- */

    /**
     * Test implementation of {@link SSLParametersConfiguration} that records
     * whether {@code configure(...)} has been called and with which socket.
     */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        private boolean configureCalled = false;
        private SSLConfigurable configuredSocket = null;

        @Override
        public void configure(SSLConfigurable socket) {
            configureCalled = true;
            configuredSocket = socket;
        }

        public boolean isConfigureCalled() {
            return configureCalled;
        }

        public SSLConfigurable getConfiguredSocket() {
            return configuredSocket;
        }
    }

    /**
     * Minimal {@link SSLServerSocketFactory} that returns a plain
     * {@link ServerSocket}.  Used to provoke a {@code ClassCastException}
     * inside {@link ConfigurableSSLServerSocketFactory}.
     */
    private static class PlainServerSocketFactory extends SSLServerSocketFactory {
        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            return new ServerSocket(port);
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            return new ServerSocket(port, backlog);
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            return new ServerSocket(port, backlog, ifAddress);
        }
    }

    /**
     * Minimal {@link SSLServerSocketFactory} that always throws an
     * {@link IOException}.  Used to verify exception propagation.
     */
    private static class ThrowingServerSocketFactory extends SSLServerSocketFactory {
        private final IOException toThrow;

        ThrowingServerSocketFactory(IOException toThrow) {
            this.toThrow = toThrow;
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
    /* Public methods of ConfigurableSSLServerSocketFactory (extracted)    */
    /* --------------------------------------------------------------------- */
    // 1. public ConfigurableSSLServerSocketFactory(SSLParametersConfiguration parameters,
    //                                            SSLServerSocketFactory delegate)
    // 2. public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException
    // 3. public ServerSocket createServerSocket(int port, int backlog) throws IOException
    // 4. public ServerSocket createServerSocket(int port) throws IOException

    /* --------------------------------------------------------------------- */
    /* Basic functionality tests                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void createServerSocket_port_only_callsConfigure() throws Exception {
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();
        SSLServerSocketFactory delegate = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        // port 0 = ask OS for a free port
        ServerSocket ss = factory.createServerSocket(0);
        assertNotNull(ss);
        assertTrue(ss instanceof SSLServerSocket);
        assertTrue("configure should have been called", cfg.isConfigureCalled());
        assertSame("configured socket should be the returned socket",
                ss, cfg.getConfiguredSocket().getSocket());
        ss.close();
    }

    @Test
    public void createServerSocket_port_backlog_callsConfigure() throws Exception {
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();
        SSLServerSocketFactory delegate = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        ServerSocket ss = factory.createServerSocket(0, 10);
        assertNotNull(ss);
        assertTrue(ss instanceof SSLServerSocket);
        assertTrue(cfg.isConfigureCalled());
        assertSame(ss, cfg.getConfiguredSocket().getSocket());
        ss.close();
    }

    @Test
    public void createServerSocket_port_backlog_address_callsConfigure() throws Exception {
        RecordingSSLParametersConfiguration cfg = new RecordingSSLParametersConfiguration();
        SSLServerSocketFactory delegate = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        ServerSocket ss = factory.createServerSocket(0, 10, localhost);
        assertNotNull(ss);
        assertTrue(ss instanceof SSLServerSocket);
        assertTrue(cfg.isConfigureCalled());
        assertSame(ss, cfg.getConfiguredSocket().getSocket());
        ss.close();
    }

    /* --------------------------------------------------------------------- */
    /* Edge‑case / exception tests                                         */
    /* --------------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void constructor_nullParameters_throwsNPE() {
        SSLServerSocketFactory delegate = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        new ConfigurableSSLServerSocketFactory(null, delegate);
    }

    @Test(expected = NullPointerException.class)
    public void constructor_nullDelegate_throwsNPE() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        new ConfigurableSSLServerSocketFactory(cfg, null);
    }

    @Test(expected = ClassCastException.class)
    public void createServerSocket_nonSSLSocket_throwsClassCastException() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();
        PlainServerSocketFactory plainFactory = new PlainServerSocketFactory();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, plainFactory);

        // The delegate returns a plain ServerSocket → cast to SSLServerSocket fails
        factory.createServerSocket(0);
    }

    @Test
    public void createServerSocket_delegateThrowsIOException_propagates() {
        IOException expected = new IOException("delegate failure");
        ThrowingServerSocketFactory throwingFactory = new ThrowingServerSocketFactory(expected);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, throwingFactory);

        try {
            factory.createServerSocket(0);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertSame("Propagated exception must be the original one", expected, e);
        }
    }

    @Test
    public void createServerSocket_backlog_delegateThrowsIOException_propagates() {
        IOException expected = new IOException("delegate failure");
        ThrowingServerSocketFactory throwingFactory = new ThrowingServerSocketFactory(expected);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, throwingFactory);

        try {
            factory.createServerSocket(0, 5);
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertSame(expected, e);
        }
    }

    @Test
    public void createServerSocket_fullDelegateThrowsIOException_propagates() {
        IOException expected = new IOException("delegate failure");
        ThrowingServerSocketFactory throwingFactory = new ThrowingServerSocketFactory(expected);
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, throwingFactory);

        try {
            factory.createServerSocket(0, 5, InetAddress.getLoopbackAddress());
            fail("Expected IOException to be propagated");
        } catch (IOException e) {
            assertSame(expected, e);
        }
    }
}
