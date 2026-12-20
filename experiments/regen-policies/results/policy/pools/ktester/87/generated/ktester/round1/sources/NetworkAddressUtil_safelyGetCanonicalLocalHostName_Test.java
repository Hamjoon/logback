package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_safelyGetCanonicalLocalHostName_Test {

    @Mock
    Context // mock Context that will be passed to the util
    mockContext;

    // a spy of the class under test
    NetworkAddressUtil utilSpy;

    @BeforeEach
    void setupBeforeEach() {
        // Create a real instance with the mocked Context and then spy it.
        NetworkAddressUtil realUtil = new NetworkAddressUtil(mockContext);
        utilSpy = spy(realUtil);
    }

    @Test
    void returnsCanonicalNameWhenNoException() {
        // GIVEN: a deterministic host name from the static method
        String expectedHostName = "my-canonical-host";
        try (MockedStatic<NetworkAddressUtil> mockedStatic = Mockito.mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getCanonicalLocalHostName).thenReturn(expectedHostName);
            // WHEN
            String actual = utilSpy.safelyGetCanonicalLocalHostName();
            // THEN
            assertEquals(expectedHostName, actual, "The method should return the canonical host name when no exception occurs");
            // No error must be logged
            verify(utilSpy, never()).addError(anyString(), any(Throwable.class));
        }
    }

    @Test
    void returnsUnknownWhenExceptionThrown() {
        // GIVEN
        UnknownHostException exception = new UnknownHostException("simulated failure");
        try (MockedStatic<NetworkAddressUtil> mockedStatic = Mockito.mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(exception);
            // WHEN
            String actual = utilSpy.safelyGetCanonicalLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "When an exception occurs the method must return UNKNOWN_LOCALHOST");
            // Verify that an error was added to the ContextAwareBase
            verify(utilSpy, times(1)).addError(eq("Failed to get canonical local hostname"), same(exception));
        }
    }

    /**
     * -----------------------------------------------------------------------
     *  UnknownHostException handling.
     * -----------------------------------------------------------------------
     */
    @Test
    void testSafelyGetCanonicalLocalHostName_UnknownHostException() {
        // GIVEN: the static method throws UnknownHostException
        UnknownHostException uhe = new UnknownHostException("simulated unknown host");
        try (MockedStatic<NetworkAddressUtil> mockedStatic = Mockito.mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(uhe);
            // WHEN
            String actual = utilSpy.safelyGetCanonicalLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "When UnknownHostException occurs the fallback UNKNOWN_LOCALHOST must be returned");
            verify(utilSpy, times(1)).addError(eq("Failed to get canonical local hostname"), same(uhe));
        }
    }

    /**
     * -----------------------------------------------------------------------
     *  SocketException handling.
     * -----------------------------------------------------------------------
     */
    @Test
    void testSafelyGetCanonicalLocalHostName_SocketException() {
        // GIVEN: the static method throws SocketException
        SocketException se = new SocketException("simulated socket failure");
        try (MockedStatic<NetworkAddressUtil> mockedStatic = Mockito.mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(se);
            // WHEN
            String actual = utilSpy.safelyGetCanonicalLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "When SocketException occurs the fallback UNKNOWN_LOCALHOST must be returned");
            verify(utilSpy, times(1)).addError(eq("Failed to get canonical local hostname"), same(se));
        }
    }

    /**
     * -----------------------------------------------------------------------
     *  SecurityException handling.
     * -----------------------------------------------------------------------
     */
    @Test
    void testSafelyGetCanonicalLocalHostName_SecurityException() {
        // GIVEN: the static method throws SecurityException
        SecurityException secEx = new SecurityException("simulated security restriction");
        try (MockedStatic<NetworkAddressUtil> mockedStatic = Mockito.mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(secEx);
            // WHEN
            String actual = utilSpy.safelyGetCanonicalLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "When SecurityException occurs the fallback UNKNOWN_LOCALHOST must be returned");
            verify(utilSpy, times(1)).addError(eq("Failed to get canonical local hostname"), same(secEx));
        }
    }
}
