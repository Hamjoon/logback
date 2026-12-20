package ch.qos.logback.core.util;

import org.junit.jupiter.api.*;
import static org.junit.jupiter.api.Assertions.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.net.SocketException;
import java.lang.reflect.Method;
import java.util.stream.Stream;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_getCanonicalLocalHostName_Test {

    /* --------------------------------------------------------------------- *
     *  Successful resolution scenarios (no exception from InetAddress).
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Successful resolution of canonical host name")
    class SuccessfulResolution {

        private static Stream<Arguments> successfulScenarios() throws Exception {
            // just to obtain a real instance
            InetAddress real = InetAddress.getLocalHost();
            return Stream.of(// normal canonical name
            Arguments.of(real.getCanonicalHostName()), // empty string
            Arguments.of(""), // IP address literal
            Arguments.of("127.0.0.1"));
        }

        @ParameterizedTest(name = "returns \"{0}\" when InetAddress#getCanonicalHostName() yields that value")
        @MethodSource("successfulScenarios")
        void getCanonicalLocalHostName_returnsValue(String canonicalName) throws Exception {
            // -----------------------------------------------------------------
            // GIVEN – mock InetAddress.getLocalHost() to return a stub whose
            //         getCanonicalHostName() returns the parameter value.
            // -----------------------------------------------------------------
            InetAddress stub = Mockito.mock(InetAddress.class);
            Mockito.when(stub.getCanonicalHostName()).thenReturn(canonicalName);
            try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
                inetMock.when(InetAddress::getLocalHost).thenReturn(stub);
                // -----------------------------------------------------------------
                // WHEN
                // -----------------------------------------------------------------
                String result = NetworkAddressUtil.getCanonicalLocalHostName();
                // -----------------------------------------------------------------
                // THEN
                // -----------------------------------------------------------------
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
            // -----------------------------------------------------------------
            // GIVEN – force InetAddress.getLocalHost() to throw UnknownHostException.
            // -----------------------------------------------------------------
            try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
                inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("forced for test"));
                // Obtain the real fallback value via reflection (this is the value we
                // expect the public method to return when the fallback is triggered).
                String expectedFallback = invokePrivateFallback();
                // -----------------------------------------------------------------
                // WHEN
                // -----------------------------------------------------------------
                String actual = NetworkAddressUtil.getCanonicalLocalHostName();
                // -----------------------------------------------------------------
                // THEN
                // -----------------------------------------------------------------
                assertEquals(expectedFallback, actual, "When getLocalHost() fails, the method should return the value from the private fallback helper");
            }
        }

        @Test
        @Disabled("Cannot reliably force getLocalAddressAsString() to throw UnknownHostException without PowerMock")
        void getCanonicalLocalHostName_propagatesUnknownHostExceptionFromFallback() {
            // This scenario would require the private fallback method to throw,
            // which is not possible to mock with plain Mockito. The test is kept
            // as documentation of the expected behaviour.
        }

        @Test
        @Disabled("Cannot reliably force getLocalAddressAsString() to throw SocketException without PowerMock")
        void getCanonicalLocalHostName_propagatesSocketExceptionFromFallback() {
            // Same limitation as above – the private helper cannot be stubbed.
        }
    }

    /* --------------------------------------------------------------------- *
     *  Propagation of unchecked/runtime exceptions from getLocalHost().
     * --------------------------------------------------------------------- */
    @Nested
    @DisplayName("Exception propagation from InetAddress#getLocalHost()")
    class ExceptionPropagation {

        @Test
        void getCanonicalLocalHostName_propagatesSocketException() {
            // -----------------------------------------------------------------
            // GIVEN – mock getLocalHost() to throw SocketException.
            // -----------------------------------------------------------------
            try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
                inetMock.when(InetAddress::getLocalHost).thenThrow(new SocketException("socket failure"));
                // -----------------------------------------------------------------
                // WHEN / THEN
                // -----------------------------------------------------------------
                assertThrows(SocketException.class, NetworkAddressUtil::getCanonicalLocalHostName, "SocketException should be propagated unchanged");
            }
        }

        @Test
        void getCanonicalLocalHostName_propagatesSecurityException() {
            // -----------------------------------------------------------------
            // GIVEN – mock getLocalHost() to throw SecurityException.
            // -----------------------------------------------------------------
            try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
                inetMock.when(InetAddress::getLocalHost).thenThrow(new SecurityException("security manager blocks call"));
                // -----------------------------------------------------------------
                // WHEN / THEN
                // -----------------------------------------------------------------
                assertThrows(SecurityException.class, NetworkAddressUtil::getCanonicalLocalHostName, "SecurityException should be propagated unchanged");
            }
        }

        @Test
        void getCanonicalLocalHostName_propagatesNullPointerExceptionWhenInetAddressIsNull() {
            // -----------------------------------------------------------------
            // GIVEN – mock getLocalHost() to return null.
            // -----------------------------------------------------------------
            try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
                inetMock.when(InetAddress::getLocalHost).thenReturn(null);
                // -----------------------------------------------------------------
                // WHEN / THEN
                // -----------------------------------------------------------------
                assertThrows(NullPointerException.class, NetworkAddressUtil::getCanonicalLocalHostName, "A null InetAddress should cause a NullPointerException");
            }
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

    @Test
    void getCanonicalLocalHostName_returnsCanonicalHostName() throws UnknownHostException, SocketException {
        // given
        InetAddress localhost = InetAddress.getLocalHost();
        String expectedCanonicalName = localhost.getCanonicalHostName();
        // when
        String actualCanonicalName = NetworkAddressUtil.getCanonicalLocalHostName();
        // then
        assertEquals(expectedCanonicalName, actualCanonicalName, "The method should return the canonical host name of the local host");
    }
}
