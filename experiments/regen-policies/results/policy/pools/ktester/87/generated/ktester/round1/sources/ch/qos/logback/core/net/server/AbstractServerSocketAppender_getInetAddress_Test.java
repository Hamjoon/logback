package ch.qos.logback.core.net.server;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.concurrent.Executor;
import javax.net.ServerSocketFactory;
import java.net.ServerSocket;
import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import java.security.Permission;
import java.net.NetPermission;

class AbstractServerSocketAppender_getInetAddress_Test {

    private TestServerSocketAppender appender;

    /**
     * Minimal concrete implementation used only for exercising the protected method.
     */
    private static class TestServerSocketAppender extends AbstractServerSocketAppender<Object> {

        // -----------------------------------------------------------------
        // Abstract method stubs – they are not used in these tests.
        // -----------------------------------------------------------------
        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }

        @Override
        protected ServerListener<RemoteReceiverClient> createServerListener(ServerSocket socket) {
            return null;
        }

        @Override
        protected ServerRunner<RemoteReceiverClient> createServerRunner(ServerListener<RemoteReceiverClient> listener, Executor executor) {
            return null;
        }

        @Override
        protected ServerSocketFactory getServerSocketFactory() throws Exception {
            // The default factory is sufficient for the tests – we never actually
            // open a socket when testing getInetAddress().
            return ServerSocketFactory.getDefault();
        }

        /**
         * Expose the protected method for the test cases.
         */
        InetAddress invokeGetInetAddress() throws UnknownHostException {
            return super.getInetAddress();
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test to avoid state leakage.
        appender = new TestServerSocketAppender();
    }

    @AfterEach
    void teardownAfterEach() {
        // Explicitly clear the reference – helps the GC and mirrors the pattern
        // used in the original test suite.
        appender = null;
    }

    @Test
    @DisplayName("getInetAddress() returns null when address is not set")
    void returnsNullWhenAddressNotSet() throws Exception {
        // By default the address property is null.
        assertNull(appender.invokeGetInetAddress(), "Expected null when no address has been configured");
    }

    @Test
    @DisplayName("getInetAddress() returns correct InetAddress for a valid host")
    void returnsInetAddressForValidHost() throws Exception {
        String host = "127.0.0.1";
        appender.setAddress(host);
        InetAddress expected = InetAddress.getByName(host);
        InetAddress actual = appender.invokeGetInetAddress();
        assertNotNull(actual, "InetAddress should not be null for a valid host");
        assertEquals(expected, actual, "Returned InetAddress does not match the expected value");
    }

    @Test
    @DisplayName("getInetAddress() throws UnknownHostException for an invalid host")
    void throwsExceptionForInvalidHost() {
        String invalidHost = "nonexistent.invalid.host.name";
        appender.setAddress(invalidHost);
        assertThrows(UnknownHostException.class, () -> appender.invokeGetInetAddress(), "Expected UnknownHostException for an invalid host name");
    }

    @Test
    @DisplayName("getInetAddress() returns null when address is not set")
    void getInetAddress_NullAddress() throws Exception {
        // By default the address property is null.
        assertNull(appender.invokeGetInetAddress(), "Expected null when no address has been configured");
    }

    @Test
    @DisplayName("getInetAddress() resolves a valid host name (localhost)")
    void getInetAddress_ValidHostname() throws Exception {
        appender.setAddress("localhost");
        InetAddress expected = InetAddress.getByName("localhost");
        InetAddress actual = appender.invokeGetInetAddress();
        assertNotNull(actual, "InetAddress should not be null for a valid host");
        assertEquals(expected, actual, "Returned InetAddress does not match the expected value for 'localhost'");
    }

    @Test
    @DisplayName("getInetAddress() resolves a numeric IP literal")
    void getInetAddress_IPLiteral() throws Exception {
        String ip = "127.0.0.1";
        appender.setAddress(ip);
        InetAddress expected = InetAddress.getByName(ip);
        InetAddress actual = appender.invokeGetInetAddress();
        assertNotNull(actual, "InetAddress should not be null for a numeric IP literal");
        assertEquals(expected, actual, "Returned InetAddress does not match the expected value for IP literal");
    }

    @Test
    @DisplayName("getInetAddress() resolves an empty string to the loopback address")
    void getInetAddress_EmptyString() throws Exception {
        // An empty string is a legal argument for InetAddress.getByName;
        // it resolves to the loopback address.
        appender.setAddress("");
        InetAddress expected = InetAddress.getLoopbackAddress();
        InetAddress actual = appender.invokeGetInetAddress();
        assertNotNull(actual, "InetAddress should not be null for empty string");
        assertEquals(expected, actual, "Empty string should resolve to the loopback address");
    }

    @Test
    @DisplayName("getInetAddress() throws UnknownHostException for an invalid host")
    void getInetAddress_InvalidHostname() {
        String invalidHost = "nonexistent.invalid.domain";
        appender.setAddress(invalidHost);
        assertThrows(UnknownHostException.class, () -> appender.invokeGetInetAddress(), "Expected UnknownHostException for an invalid host name");
    }

    @Test
    @DisplayName("getInetAddress() propagates SecurityException when DNS resolution is denied")
    void getInetAddress_SecurityException() {
        // The SecurityManager API is deprecated and may be disabled on recent JDKs.
        // If we cannot install a SecurityManager, skip this test.
        try {
            System.setSecurityManager(new SecurityManager() {

                @Override
                public void checkPermission(Permission perm) {
                    // Block only DNS resolution (NetPermission "resolve").
                    if (perm instanceof NetPermission && "resolve".equals(perm.getName())) {
                        throw new SecurityException("DNS resolution blocked by test SecurityManager");
                    }
                    // Allow everything else.
                }
            });
        } catch (UnsupportedOperationException | SecurityException e) {
            // SecurityManager cannot be installed – skip the test.
            Assumptions.assumeTrue(false, "SecurityManager not supported on this JDK; skipping test.");
            // unreachable, but keeps the compiler happy.
            return;
        }
        try {
            appender.setAddress("localhost");
            assertThrows(SecurityException.class, () -> appender.invokeGetInetAddress(), "Expected SecurityException when SecurityManager blocks DNS resolution");
        } finally {
            // Restore the original SecurityManager (may be null).
            System.setSecurityManager(null);
        }
    }
}
