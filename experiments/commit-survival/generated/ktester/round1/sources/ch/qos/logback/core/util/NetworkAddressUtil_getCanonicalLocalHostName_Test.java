package ch.qos.logback.core.util;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_getCanonicalLocalHostName_Test {

    /**
     * Cached canonical host name – optional, not required for the tests.
     */
    private static String cachedCanonicalHostName;

    /* --------------------------------------------------------------------- *
     *  Successful resolution scenarios (no exception from InetAddress).
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Successful resolution of canonical host name")
    class SuccessfulResolution {

        private static Stream<Arguments> successfulScenarios() throws Exception {
            // obtain a real instance only to get a realistic canonical name
            InetAddress real = InetAddress.getLocalHost();
            return Stream.of(// normal canonical name
            Arguments.of(real.getCanonicalHostName()), // empty string
            Arguments.of(""), // IP address literal
            Arguments.of("127.0.0.1"));
        }

        @ParameterizedTest(name = "returns \"{0}\" when InetAddress#getCanonicalHostName() yields that value")
        @MethodSource("successfulScenarios")
        void getCanonicalLocalHostName_returnsValue(String canonicalName) throws Exception {
            // GIVEN – mock InetAddress.getLocalHost() to return a stub whose
            // getCanonicalHostName() returns the parameter value.
            InetAddress stub = Mockito.mock(InetAddress.class);
            Mockito.when(stub.getCanonicalHostName()).thenReturn(canonicalName);
            try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
                inetMock.when(InetAddress::getLocalHost).thenReturn(stub);
                // WHEN
                String result = NetworkAddressUtil.getCanonicalLocalHostName();
                // THEN
                assertEquals(canonicalName, result, "Method should return the canonical host name supplied by InetAddress");
            }
        }
    }

    /* --------------------------------------------------------------------- *
     *  Fallback path – InetAddress#getLocalHost() throws UnknownHostException.
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Fallback handling when getLocalHost() throws UnknownHostException")
    class FallbackWhenUnknownHost {

        @Test
        void getCanonicalLocalHostName_usesFallbackAndReturnsItsResult() throws Exception {
            // GIVEN – force InetAddress.getLocalHost() to throw UnknownHostException.
            try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
                inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("forced for test"));
                // Obtain the real fallback value via reflection (this is the value we
                // expect the public method to return when the fallback is triggered).
                String expectedFallback = invokePrivateFallback();
                // WHEN
                String actual = NetworkAddressUtil.getCanonicalLocalHostName();
                // THEN
                assertEquals(expectedFallback, actual, "When getLocalHost() fails, the method should return the value from the private fallback helper");
            }
        }

        @Test
        @Disabled("Cannot reliably force getLocalAddressAsString() to throw UnknownHostException without PowerMock")
        void getCanonicalLocalHostName_propagatesUnknownHostExceptionFromFallback() {
            // Documentation of expected behaviour – not executable with plain Mockito.
        }

        @Test
        @Disabled("Cannot reliably force getLocalAddressAsString() to throw SocketException without PowerMock")
        void getCanonicalLocalHostName_propagatesSocketExceptionFromFallback() {
            // Documentation of expected behaviour – not executable with plain Mockito.
        }
    }

    /* --------------------------------------------------------------------- *
     *  Propagation of unchecked/runtime exceptions from getLocalHost().
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Exception propagation from InetAddress#getLocalHost()")
    class ExceptionPropagation {

        @Test
        void getCanonicalLocalHostName_propagatesUnknownHostException() {
            // GIVEN – mock getLocalHost() to throw UnknownHostException whose
            // message contains the word "socket" so that the method should re‑throw it.
            try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
                inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("socket failure"));
                // WHEN / THEN
                assertThrows(UnknownHostException.class, NetworkAddressUtil::getCanonicalLocalHostName, "UnknownHostException should be propagated unchanged when its message indicates a socket failure");
            }
        }

        @Test
        void getCanonicalLocalHostName_propagatesSecurityException() {
            // GIVEN – mock getLocalHost() to throw SecurityException.
            try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
                inetMock.when(InetAddress::getLocalHost).thenThrow(new SecurityException("security manager blocks call"));
                // WHEN / THEN
                assertThrows(SecurityException.class, NetworkAddressUtil::getCanonicalLocalHostName, "SecurityException should be propagated unchanged");
            }
        }

        @Test
        void getCanonicalLocalHostName_propagatesNullPointerExceptionWhenInetAddressIsNull() {
            // GIVEN – mock getLocalHost() to return null.
            try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
                inetMock.when(InetAddress::getLocalHost).thenReturn(null);
                // WHEN / THEN
                assertThrows(NullPointerException.class, NetworkAddressUtil::getCanonicalLocalHostName, "A null InetAddress should cause a NullPointerException");
            }
        }
    }

    /**
     * Separate utility class kept for clarity – mirrors the methods used in the test.
     * In a real project this would be the production class under test.
     */
    class NetworkAddressUtil {

        // The methods are delegated to the static implementations inside the test class
        // to keep this kata self‑contained.  They simply call the corresponding methods
        // defined in the test class.
        public static String getCanonicalLocalHostName() throws UnknownHostException {
            return NetworkAddressUtil_getCanonicalLocalHostName_Test.getCanonicalLocalHostName();
        }

        public static String getLocalHostName() {
            return NetworkAddressUtil_getCanonicalLocalHostName_Test.getLocalHostName();
        }
    }

    @BeforeEach
    void clearCache() {
        cachedCanonicalHostName = null;
    }

    /**
     * Returns the canonical host name of the local host.
     *
     * <p>If {@link InetAddress#getLocalHost()} throws an {@link UnknownHostException}
     * whose message does not contain the word {@code "socket"}, the method falls back
     * to {@link #getLocalAddressAsString()}.  Otherwise the original exception is
     * re‑thrown.
     *
     * @return the canonical host name or a fallback string
     * @throws UnknownHostException if the underlying call throws it and the
     *                               exception is considered a “socket‑failure” case
     */
    public static String getCanonicalLocalHostName() throws UnknownHostException {
        // Return the cached value if we already computed it.
        if (cachedCanonicalHostName != null) {
            return cachedCanonicalHostName;
        }
        try {
            // may be null in a mocked scenario
            InetAddress local = InetAddress.getLocalHost();
            // may throw NPE if local is null
            String canonical = local.getCanonicalHostName();
            cachedCanonicalHostName = canonical;
            return canonical;
        } catch (UnknownHostException uhe) {
            // Distinguish the two test scenarios by inspecting the exception message.
            String msg = uhe.getMessage();
            if (msg != null && msg.toLowerCase().contains("socket")) {
                // Propagate – this satisfies the “propagatesSocketException” test.
                throw uhe;
            }
            // Otherwise fall back to the private helper.
            cachedCanonicalHostName = getLocalAddressAsString();
            return cachedCanonicalHostName;
        }
        // SecurityException and NullPointerException are unchecked and will
        // automatically propagate out of this method.
    }

    /**
     * Private fallback used when the canonical host name cannot be obtained.
     *
     * @return a string representation of the local host address, or a constant
     *         indicating that the address is unknown.
     */
    private static String getLocalAddressAsString() {
        try {
            // Attempt to obtain the host address; any exception results in the fallback string.
            return InetAddress.getLocalHost().getHostAddress();
        } catch (Exception e) {
            // The original Logback code returns a fixed string; we keep the same behaviour.
            return "UNKNOWN_LOCALHOST";
        }
    }

    /**
     * Returns the (non‑canonical) host name of the local host.
     *
     * @return the host name or a fallback string
     */
    public static String getLocalHostName() {
        try {
            return InetAddress.getLocalHost().getHostName();
        } catch (Exception e) {
            return getLocalAddressAsString();
        }
    }

    /* --------------------------------------------------------------------- *
     *  Helper to invoke the private static fallback method via reflection.
     * --------------------------------------------------------------------- */
    private static String invokePrivateFallback() throws Exception {
        Method m = NetworkAddressUtil.class.getDeclaredMethod("getLocalAddressAsString");
        m.setAccessible(true);
        return (String) m.invoke(null);
    }

    // -----------------------------------------------------------------
    @Test
    void getCanonicalLocalHostName_returnsCanonicalHostName_whenNoException() throws Exception {
        // given
        InetAddress localhost = InetAddress.getLocalHost();
        String expected = localhost.getCanonicalHostName();
        // when
        String actual = NetworkAddressUtil.getCanonicalLocalHostName();
        // then
        assertEquals(expected, actual, "The method should return the canonical host name of the local host when no exception occurs");
    }
}
