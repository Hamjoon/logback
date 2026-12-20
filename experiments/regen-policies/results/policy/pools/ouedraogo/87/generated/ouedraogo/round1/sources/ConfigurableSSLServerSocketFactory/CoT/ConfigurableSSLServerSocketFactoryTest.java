package ch.qos.logback.core.net.ssl;

import org.junit.Test;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;
import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;

import static org.junit.Assert.*;

/**
 * Unit tests for {@link ConfigurableSSLServerSocketFactory}.
 *
 * The tests cover:
 * <ul>
 *   <li>Basic successful creation of server sockets via each overload.</li>
 *   <li>Verification that the {@link SSLParametersConfiguration} is applied.</li>
 *   <li>Edge‑case handling such as {@code null} parameters and delegate‑thrown {@link IOException}.</li>
 *   <li>Behaviour when an {@link InetAddress} is supplied.</li>
 * </ul>
 *
 * No external mocking frameworks are used – the tests rely on real
 * {@link SSLServerSocket} instances produced by the default SSL provider.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    /**
     * Simple delegating {@link SSLServerSocketFactory} that can be instructed to
     * throw an {@link IOException} on creation.  It forwards all successful calls
     * to the platform default {@link SSLServerSocketFactory}.
     */
    private static class DelegatingSSLServerSocketFactory extends SSLServerSocketFactory {
        private final SSLServerSocketFactory realFactory;
        private final boolean failOnCreate;

        DelegatingSSLServerSocketFactory(SSLServerSocketFactory realFactory, boolean failOnCreate) {
            this.realFactory = realFactory;
            this.failOnCreate = failOnCreate;
        }

        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            if (failOnCreate) {
                throw new IOException("forced failure");
            }
            return realFactory.createServerSocket(port);
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            if (failOnCreate) {
                throw new IOException("forced failure");
            }
            return realFactory.createServerSocket(port, backlog);
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            if (failOnCreate) {
                throw new IOException("forced failure");
            }
            return realFactory.createServerSocket(port, backlog, ifAddress);
        }
    }

    /**
     * Helper that creates a fresh {@link SSLParametersConfiguration}
     * with a few deterministic settings that are supported by the default
     * SSL implementation on the JVM.
     */
    private SSLParametersConfiguration buildTestConfiguration() {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Choose a protocol that is guaranteed to be present on a typical JDK.
        // TLSv1.2 is a safe choice for modern runtimes.
        cfg.setIncludedProtocols("TLSv1.2");
        cfg.setNeedClientAuth(Boolean.TRUE);
        // No cipher suite manipulation – keep defaults to avoid illegal arguments.
        return cfg;
    }

    /**
     * -----------------------------------------------------------------
     *  PUBLIC METHOD: createServerSocket(int port)
     * -----------------------------------------------------------------
     */
    @Test
    public void testCreateServerSocket_portOnly_success() throws Exception {
        SSLParametersConfiguration cfg = buildTestConfiguration();
        SSLServerSocketFactory delegate = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        // port 0 lets the OS pick an available port
        ServerSocket ss = factory.createServerSocket(0);
        assertNotNull("Factory must return a non‑null socket", ss);
        assertTrue("Returned socket must be an SSLServerSocket", ss instanceof SSLServerSocket);

        SSLServerSocket sslSocket = (SSLServerSocket) ss;

        // Verify that the configuration was applied
        assertArrayEquals("Enabled protocols should contain TLSv1.2",
                new String[]{"TLSv1.2"}, sslSocket.getEnabledProtocols());

        assertTrue("Need client auth should be enabled", sslSocket.getNeedClientAuth());
    }

    /**
     * -----------------------------------------------------------------
     *  PUBLIC METHOD: createServerSocket(int port, int backlog)
     * -----------------------------------------------------------------
     */
    @Test
    public void testCreateServerSocket_portAndBacklog_success() throws Exception {
        SSLParametersConfiguration cfg = buildTestConfiguration();
        SSLServerSocketFactory delegate = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        // Use a small backlog; the exact value is not observable after creation,
        // but the call must succeed without throwing.
        ServerSocket ss = factory.createServerSocket(0, 5);
        assertNotNull(ss);
        assertTrue(ss instanceof SSLServerSocket);
    }

    /**
     * -----------------------------------------------------------------
     *  PUBLIC METHOD: createServerSocket(int port, int backlog, InetAddress ifAddress)
     * -----------------------------------------------------------------
     */
    @Test
    public void testCreateServerSocket_withInetAddress_success() throws Exception {
        SSLParametersConfiguration cfg = buildTestConfiguration();
        SSLServerSocketFactory delegate = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        InetAddress loopback = InetAddress.getByName("127.0.0.1");
        ServerSocket ss = factory.createServerSocket(0, 0, loopback);
        assertNotNull(ss);
        assertTrue(ss instanceof SSLServerSocket);

        // The socket should be bound to the supplied local address
        assertEquals("Socket should be bound to the loopback interface",
                loopback, ss.getInetAddress());
    }

    /**
     * -----------------------------------------------------------------
     *  EDGE CASE: delegate throws IOException – the factory must propagate it.
     * -----------------------------------------------------------------
     */
    @Test(expected = IOException.class)
    public void testCreateServerSocket_delegateThrowsIOException_propagates() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        // Delegating factory configured to fail on every create* call
        SSLServerSocketFactory failingDelegate =
                new DelegatingSSLServerSocketFactory((SSLServerSocketFactory) SSLServerSocketFactory.getDefault(),
                        true);

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, failingDelegate);

        // Any overload should result in the IOException being thrown.
        factory.createServerSocket(0);
    }

    /**
     * -----------------------------------------------------------------
     *  EDGE CASE: null SSLParametersConfiguration – expect NPE when configure() is invoked.
     * -----------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testCreateServerSocket_nullParametersConfiguration_throwsNPE() throws Exception {
        SSLServerSocketFactory delegate = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        // Pass a null configuration; the factory stores it but will hit NPE
        // when trying to call configure() on a null reference.
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(null, delegate);

        // The NPE is thrown inside the method body, not at construction time.
        factory.createServerSocket(0);
    }

    /**
     * -----------------------------------------------------------------
     *  EDGE CASE: null delegate – constructor should accept it (no explicit guard),
     *  but a call to any create* method will throw NPE.
     * -----------------------------------------------------------------
     */
    @Test(expected = NullPointerException.class)
    public void testCreateServerSocket_nullDelegate_throwsNPE() throws Exception {
        SSLParametersConfiguration cfg = new SSLParametersConfiguration();

        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, null);

        // Attempt to create a socket – the delegate is null, leading to NPE.
        factory.createServerSocket(0);
    }

    /**
     * -----------------------------------------------------------------
     *  VERIFY that the overloaded methods delegate correctly to the same
     *  underlying implementation (i.e., they all return an SSLServerSocket
     *  that has been configured).
     * -----------------------------------------------------------------
     */
    @Test
    public void testAllOverloadsConfigureSocketConsistently() throws Exception {
        SSLParametersConfiguration cfg = buildTestConfiguration();
        SSLServerSocketFactory delegate = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();
        ConfigurableSSLServerSocketFactory factory =
                new ConfigurableSSLServerSocketFactory(cfg, delegate);

        ServerSocket s1 = factory.createServerSocket(0);
        ServerSocket s2 = factory.createServerSocket(0, 10);
        InetAddress any = InetAddress.getByName("0.0.0.0");
        ServerSocket s3 = factory.createServerSocket(0, 10, any);

        // All sockets must be SSLServerSocket instances and must have the same
        // configuration applied.
        for (ServerSocket ss : new ServerSocket[]{s1, s2, s3}) {
            assertTrue(ss instanceof SSLServerSocket);
            SSLServerSocket ssl = (SSLServerSocket) ss;
            assertArrayEquals(new String[]{"TLSv1.2"}, ssl.getEnabledProtocols());
            assertTrue(ssl.getNeedClientAuth());
        }
    }
}
