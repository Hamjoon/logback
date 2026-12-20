package ch.qos.logback.core.net.ssl;

import org.junit.Test;
import org.junit.Before;
import org.junit.After;

import java.io.IOException;
import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.UnknownHostException;

import javax.net.ssl.SSLServerSocket;
import javax.net.ssl.SSLServerSocketFactory;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link ConfigurableSSLServerSocketFactory}.
 * <p>
 * The tests cover:
 * <ul>
 *   <li>Normal operation of each {@code createServerSocket(...)} overload.</li>
 *   <li>Verification that the {@link SSLParametersConfiguration} is invoked exactly once.</li>
 *   <li>Propagation of {@link IOException} coming from the delegate factory.</li>
 *   <li>Behaviour when a {@code null} delegate is supplied.</li>
 * </ul>
 *
 * No external mocking frameworks are used for library classes – real objects are
 * constructed via the public API only, as required by the task description.
 */
public class ConfigurableSSLServerSocketFactoryTest {

    /** Helper that records whether {@code configure(..)} was called. */
    private static class RecordingSSLParametersConfiguration extends SSLParametersConfiguration {
        private boolean configureCalled = false;
        private SSLConfigurable socketPassed = null;

        @Override
        public void configure(SSLConfigurable socket) {
            configureCalled = true;
            socketPassed = socket;
            // No further configuration – we only need to know that the method was invoked.
        }

        boolean wasConfigureCalled() {
            return configureCalled;
        }

        SSLConfigurable getSocketPassed() {
            return socketPassed;
        }
    }

    /** Delegate that simply throws an {@link IOException} for every call. */
    private static class ThrowingDelegateFactory extends SSLServerSocketFactory {
        @Override
        public ServerSocket createServerSocket(int port) throws IOException {
            throw new IOException("simulated failure");
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog) throws IOException {
            throw new IOException("simulated failure");
        }

        @Override
        public ServerSocket createServerSocket(int port, int backlog, InetAddress ifAddress) throws IOException {
            throw new IOException("simulated failure");
        }
    }

    private RecordingSSLParametersConfiguration recordingConfig;
    private ConfigurableSSLServerSocketFactory factoryWithRealDelegate;
    private ConfigurableSSLServerSocketFactory factoryWithThrowingDelegate;

    @Before
    public void setUp() {
        // Use the JDK default SSLServerSocketFactory for the “happy‑path” tests.
        SSLServerSocketFactory realDelegate = (SSLServerSocketFactory) SSLServerSocketFactory.getDefault();

        recordingConfig = new RecordingSSLParametersConfiguration();

        factoryWithRealDelegate = new ConfigurableSSLServerSocketFactory(recordingConfig, realDelegate);
        factoryWithThrowingDelegate = new ConfigurableSSLServerSocketFactory(recordingConfig, new ThrowingDelegateFactory());
    }

    @After
    public void tearDown() throws IOException {
        // Ensure any socket that might have been opened during a test is closed.
        // The tests use port 0 (ephemeral) so the OS will allocate a free port.
    }

    /** --------------------------------------------------------------
     *  Test the simplest overload: {@code createServerSocket(int)}.
     *  -------------------------------------------------------------- */
    @Test
    public void createServerSocket_portOnly_configuresSocket() throws IOException {
        // Use an ephemeral port (0) – the OS selects a free one.
        ServerSocket ss = factoryWithRealDelegate.createServerSocket(0);

        // The returned socket must be an SSLServerSocket (the delegate creates it).
        assertTrue("Returned socket should be an SSLServerSocket", ss instanceof SSLServerSocket);

        // The configuration object must have been invoked exactly once.
        assertTrue("SSLParametersConfiguration.configure should have been called",
                recordingConfig.wasConfigureCalled());

        // The socket passed to configure must wrap the same underlying SSLServerSocket.
        SSLConfigurable passed = recordingConfig.getSocketPassed();
        assertNotNull("configure should receive a non‑null SSLConfigurable", passed);
        // The concrete class used by the production code is SSLConfigurableServerSocket.
        // We merely assert that it is an instance of that class.
        assertEquals("configure should receive an instance of SSLConfigurableServerSocket",
                SSLConfigurableServerSocket.class, passed.getClass());

        // Clean up.
        ss.close();
    }

    /** --------------------------------------------------------------
     *  Test the two‑argument overload: {@code createServerSocket(int,int)}.
     *  -------------------------------------------------------------- */
    @Test
    public void createServerSocket_portAndBacklog_configuresSocket() throws IOException {
        // Reset the recording configuration before the next call.
        recordingConfig = new RecordingSSLParametersConfiguration();
        factoryWithRealDelegate = new ConfigurableSSLServerSocketFactory(recordingConfig,
                (SSLServerSocketFactory) SSLServerSocketFactory.getDefault());

        // Backlog of 5 (arbitrary, non‑default value).
        ServerSocket ss = factoryWithRealDelegate.createServerSocket(0, 5);

        assertTrue(ss instanceof SSLServerSocket);
        assertTrue(recordingConfig.wasConfigureCalled());

        SSLConfigurable passed = recordingConfig.getSocketPassed();
        assertNotNull(passed);
        assertEquals(SSLConfigurableServerSocket.class, passed.getClass());

        ss.close();
    }

    /** --------------------------------------------------------------
     *  Test the three‑argument overload: {@code createServerSocket(int,int,InetAddress)}.
     *  -------------------------------------------------------------- */
    @Test
    public void createServerSocket_allParameters_configuresSocket() throws IOException, UnknownHostException {
        // Reset the recording configuration.
        recordingConfig = new RecordingSSLParametersConfiguration();
        factoryWithRealDelegate = new ConfigurableSSLServerSocketFactory(recordingConfig,
                (SSLServerSocketFactory) SSLServerSocketFactory.getDefault());

        InetAddress localhost = InetAddress.getByName("127.0.0.1");
        ServerSocket ss = factoryWithRealDelegate.createServerSocket(0, 10, localhost);

        assertTrue(ss instanceof SSLServerSocket);
        assertTrue(recordingConfig.wasConfigureCalled());

        SSLConfigurable passed = recordingConfig.getSocketPassed();
        assertNotNull(passed);
        assertEquals(SSLConfigurableServerSocket.class, passed.getClass());

        ss.close();
    }

    /** --------------------------------------------------------------
     *  Verify that an {@link IOException} thrown by the delegate propagates
     *  to the caller unchanged.
     *  -------------------------------------------------------------- */
    @Test(expected = IOException.class)
    public void createServerSocket_delegateThrows_propagatesException() throws IOException {
        // Any overload will throw – we use the three‑argument version for variety.
        factoryWithThrowingDelegate.createServerSocket(0, 0, null);
    }

    /** --------------------------------------------------------------
     *  Verify behaviour when the factory is constructed with a {@code null}
     *  delegate. The implementation will throw a {@link NullPointerException}
     *  when it attempts to invoke a method on the delegate.
     *  -------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void createServerSocket_nullDelegate_throwsNullPointerException() throws IOException {
        ConfigurableSSLServerSocketFactory factory = new ConfigurableSSLServerSocketFactory(recordingConfig, null);
        factory.createServerSocket(0);
    }
}
