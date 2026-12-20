package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.anyString;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_safelyGetCanonicalLocalHostName_Test {

    /**
     * Mocked Logback context passed to the utility
     */
    private Context mockContext;

    /**
     * Instance under test – a spy so we can verify calls to addError()
     */
    private NetworkAddressUtil utilSpy;

    /**
     * Holds the static mock for NetworkAddressUtil.getCanonicalLocalHostName()
     */
    private MockedStatic<NetworkAddressUtil> staticMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a mock Context – its behaviour is not needed for the tests
        mockContext = mock(Context.class);
        // Create a real instance and then spy on it to capture protected addError()
        NetworkAddressUtil realUtil = new NetworkAddressUtil(mockContext);
        utilSpy = spy(realUtil);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock if it was created in a test
        if (staticMock != null) {
            staticMock.close();
            staticMock = null;
        }
    }

    /**
     * Supplies one instance of each exception type that {@code safelyGetCanonicalLocalHostName} catches.
     */
    private static Stream<Throwable> exceptionProvider() {
        return Stream.of(new UnknownHostException("UHE test"), new SocketException("SE test"), new SecurityException("SEC test"));
    }

    @Test
    void safelyGetCanonicalLocalHostName_returnsCanonicalName_whenNoException() throws Exception {
        // GIVEN – the static method returns a valid host name
        staticMock = Mockito.mockStatic(NetworkAddressUtil.class);
        staticMock.when(NetworkAddressUtil::getCanonicalLocalHostName).thenReturn("my-canonical-host");
        // WHEN – the method under test is invoked
        String result = utilSpy.safelyGetCanonicalLocalHostName();
        // THEN – the returned name matches the static method and no error is logged
        assertEquals("my-canonical-host", result);
        verify(utilSpy, never()).addError(anyString(), any(Throwable.class));
    }

    @Test
    void safelyGetCanonicalLocalHostName_returnsUnknownLocalhost_whenExceptionThrown() throws Exception {
        // GIVEN – the static method throws an exception (could be any of the three caught types)
        staticMock = Mockito.mockStatic(NetworkAddressUtil.class);
        staticMock.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(new UnknownHostException("simulated failure"));
        // WHEN – the method under test is invoked
        String result = utilSpy.safelyGetCanonicalLocalHostName();
        // THEN – the fallback constant is returned and an error is recorded
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
        verify(utilSpy, times(1)).addError(eq("Failed to get canonical local hostname"), any(UnknownHostException.class));
    }

    @Test
    void safelyGetCanonicalLocalHostName_returnsUnknownLocalhost_whenSocketExceptionThrown() throws Exception {
        // GIVEN – the static method throws a SocketException
        staticMock = Mockito.mockStatic(NetworkAddressUtil.class);
        staticMock.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(new SocketException("simulated socket failure"));
        // WHEN
        String result = utilSpy.safelyGetCanonicalLocalHostName();
        // THEN
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
        verify(utilSpy, times(1)).addError(eq("Failed to get canonical local hostname"), any(SocketException.class));
    }

    @Test
    void safelyGetCanonicalLocalHostName_returnsUnknownLocalhost_whenSecurityExceptionThrown() throws Exception {
        // GIVEN – the static method throws a SecurityException
        staticMock = Mockito.mockStatic(NetworkAddressUtil.class);
        staticMock.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(new SecurityException("simulated security failure"));
        // WHEN
        String result = utilSpy.safelyGetCanonicalLocalHostName();
        // THEN
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
        verify(utilSpy, times(1)).addError(eq("Failed to get canonical local hostname"), any(SecurityException.class));
    }

    /**
     * --------------------------------------------------------------
     *  NULL HOSTNAME HANDLING
     *  --------------------------------------------------------------
     */
    @Test
    void safelyGetCanonicalLocalHostName_returnsNull_whenStaticMethodReturnsNull() throws Exception {
        // GIVEN – the static helper returns null (no exception)
        staticMock = Mockito.mockStatic(NetworkAddressUtil.class);
        staticMock.when(NetworkAddressUtil::getCanonicalLocalHostName).thenReturn(null);
        // WHEN – invoke the method under test
        String result = utilSpy.safelyGetCanonicalLocalHostName();
        // THEN – null is propagated and no error is recorded
        assertNull(result, "Expected null to be returned when static method returns null");
        verify(utilSpy, never()).addError(anyString(), any(Throwable.class));
    }

    /**
     * --------------------------------------------------------------
     *  EXCEPTION HANDLING – individual tests
     *  --------------------------------------------------------------
     */
    @Test
    void safelyGetCanonicalLocalHostName_returnsUnknownLocalhost_whenUnknownHostExceptionThrown() throws Exception {
        staticMock = Mockito.mockStatic(NetworkAddressUtil.class);
        staticMock.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(new UnknownHostException("simulated failure"));
        String result = utilSpy.safelyGetCanonicalLocalHostName();
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
        verify(utilSpy, times(1)).addError(eq("Failed to get canonical local hostname"), any(UnknownHostException.class));
    }

    /**
     * --------------------------------------------------------------
     *  EXCEPTION HANDLING – parameterized generic test
     *  --------------------------------------------------------------
     */
    @ParameterizedTest(name = "{index} => exception={0}")
    @MethodSource("exceptionProvider")
    void safelyGetCanonicalLocalHostName_returnsUnknownLocalhost_forAllCaughtExceptions(Throwable exception) throws Exception {
        // GIVEN – static method throws the supplied exception
        staticMock = Mockito.mockStatic(NetworkAddressUtil.class);
        staticMock.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(exception);
        // WHEN
        String result = utilSpy.safelyGetCanonicalLocalHostName();
        // THEN – fallback constant is returned and error is logged
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
        verify(utilSpy, times(1)).addError(eq("Failed to get canonical local hostname"), eq(exception));
    }
}
