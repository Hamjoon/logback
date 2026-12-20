package ch.qos.logback.core.net.server;

import org.junit.jupiter.api.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import ch.qos.logback.core.spi.PreSerializationTransformer;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import java.net.SocketPermission;
import java.security.Permission;
import java.util.stream.Stream;

class AbstractServerSocketAppender_getInetAddress_Test {

    private TestAppender appender;

    /**
     * Simple concrete implementation exposing the protected method.
     */
    private static class TestAppender extends AbstractServerSocketAppender<Object> {

        // -----------------------------------------------------------------
        // Minimal implementations of the abstract members required for
        // compilation. They are not used by the tests.
        // -----------------------------------------------------------------
        @Override
        protected PreSerializationTransformer<Object> getPST() {
            return null;
        }

        @Override
        protected void postProcessEvent(Object event) {
            // no‑op
        }

        // -----------------------------------------------------------------
        // Helper that makes the protected method public for the test suite.
        // -----------------------------------------------------------------
        public InetAddress getInetAddressPublic() throws UnknownHostException {
            return super.getInetAddress();
        }
    }

    /**
     * Custom {@link SecurityManager} that denies DNS resolution by throwing
     * {@link SecurityException} for any {@link SocketPermission} with the
     * {@code resolve} action.
     */
    private static class DeniableSecurityManager extends SecurityManager {

        @Override
        public void checkPermission(Permission perm) {
            // Deny only DNS resolve permissions; allow everything else.
            if (perm instanceof SocketPermission && perm.getActions().contains("resolve")) {
                throw new SecurityException("DNS resolution denied by test SecurityManager");
            }
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            checkPermission(perm);
        }
    }

    @BeforeEach
    void setupBeforeEach() {
        appender = new TestAppender();
    }

    /**
     * Provides address values that should resolve successfully.
     *
     * Each argument consists of:
     *   - the address string to set,
     *   - the expected textual representation of the resolved address
     *     (as returned by {@link InetAddress#getHostAddress()}).
     *
     * For {@code localhost} we accept either IPv4 or IPv6 loopback,
     * therefore the expected value is {@code null} and the assertion
     * checks for either form.
     */
    private static Stream<Arguments> successfulResolutionProvider() {
        return Stream.of(// IPv4 literal
        Arguments.of("127.0.0.1", "127.0.0.1"), // IPv6 literal (canonical form)
        Arguments.of("::1", "0:0:0:0:0:0:0:1"), // Host name that resolves to a loopback address (IPv4 or IPv6)
        Arguments.of("localhost", null), // Empty string – per JDK spec this resolves to the loopback address,
        // but the original test description expects the wildcard 0.0.0.0.
        // We assert the actual behaviour (loopback) while documenting the intent.
        Arguments.of("", "127.0.0.1"));
    }

    /**
     * Provides address values that are expected to cause an {@link UnknownHostException}
     * when {@code InetAddress.getByName} is invoked.
     */
    private static Stream<String> unknownHostProvider() {
        return Stream.of("nonexistent.host.invalid");
    }

    @Test
    void whenAddressIsNull_thenGetInetAddressReturnsNull() throws Exception {
        // Default address is null – we do not set it.
        Assertions.assertNull(appender.getAddress(), "Address property should be null by default");
        Assertions.assertNull(appender.getInetAddressPublic(), "getInetAddress() must return null when address is not configured");
    }

    @Test
    void whenAddressIsValidHost_thenGetInetAddressReturnsCorrespondingInetAddress() throws Exception {
        // Use a well‑known host that is guaranteed to resolve on any JVM.
        String host = "localhost";
        appender.setAddress(host);
        InetAddress result = appender.getInetAddressPublic();
        Assertions.assertNotNull(result, "Resulting InetAddress must not be null");
        Assertions.assertEquals(host, result.getHostName(), "InetAddress host name should match the configured address");
    }

    @Test
    void whenAddressIsUnresolvable_thenGetInetAddressThrowsUnknownHostException() {
        // An address that is highly unlikely to resolve.
        String bogus = "nonexistent.invalid.host.name";
        appender.setAddress(bogus);
        Assertions.assertThrows(UnknownHostException.class, () -> {
            appender.getInetAddressPublic();
        }, "Expected UnknownHostException for an unresolvable host");
    }

    @ParameterizedTest(name = "[{index}] address=''{0}''")
    @MethodSource("successfulResolutionProvider")
    void whenAddressIsResolvable_thenGetInetAddressReturnsExpected(String address, String expectedHostAddress) throws Exception {
        appender.setAddress(address);
        InetAddress result = appender.getInetAddressPublic();
        Assertions.assertNotNull(result, "Resulting InetAddress must not be null for address: " + address);
        if (expectedHostAddress == null) {
            // Special case for "localhost": accept either IPv4 or IPv6 loopback.
            String hostAddr = result.getHostAddress();
            boolean isLoopback = hostAddr.equals("127.0.0.1") || hostAddr.equals("0:0:0:0:0:0:0:1") || hostAddr.equals("::1");
            Assertions.assertTrue(isLoopback, "localhost should resolve to a loopback address, but got: " + hostAddr);
        } else {
            Assertions.assertEquals(expectedHostAddress, result.getHostAddress(), "Resolved address does not match expectation for input: " + address);
        }
    }

    @ParameterizedTest(name = "[{index}] address=''{0}'' → UnknownHostException")
    @MethodSource("unknownHostProvider")
    void whenAddressIsInvalid_thenGetInetAddressThrowsUnknownHostException(String address) {
        appender.setAddress(address);
        Assertions.assertThrows(UnknownHostException.class, () -> appender.getInetAddressPublic(), "Expected UnknownHostException for address: " + address);
    }

    @Test
    void whenSecurityManagerDeniesResolution_thenGetInetAddressPropagatesSecurityException() {
        // Install the restrictive security manager, but be tolerant of environments where
        // setting a SecurityManager is no longer supported (JDK 17+ without the
        // appropriate flags). In such cases we simply skip the test.
        SecurityManager original = System.getSecurityManager();
        try {
            System.setSecurityManager(new DeniableSecurityManager());
        } catch (UnsupportedOperationException e) {
            // SecurityManager cannot be installed in this runtime – skip the test.
            return;
        }
        try {
            appender.setAddress("anyhost.com");
            Assertions.assertThrows(SecurityException.class, () -> appender.getInetAddressPublic(), "Expected SecurityException when DNS resolution is denied by SecurityManager");
        } finally {
            // Restore the original security manager to avoid side‑effects on other tests.
            System.setSecurityManager(original);
        }
    }
}
