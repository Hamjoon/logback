package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_safelyGetCanonicalLocalHostName_Test {

    @Mock
    Context // mock of the Context dependency
    mockContext;

    // instance under test
    NetworkAddressUtil addressUtil;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise the class under test with the mocked Context.
        // NetworkAddressUtil has a constructor that requires a Context.
        addressUtil = new NetworkAddressUtil(mockContext);
    }

    /**
     * Supplies the different exception instances used by the parameterized test.
     */
    private static Stream<Exception> exceptionProvider() {
        return Stream.of(new UnknownHostException("host not found"), new SocketException("socket error"), new SecurityException("security violation"));
    }

    @Test
    void safelyGetCanonicalLocalHostName_returnsCanonicalNameOnSuccess() {
        // GIVEN
        String expectedHostName = "my-host.example.com";
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getCanonicalLocalHostName).thenReturn(expectedHostName);
            // Use a spy to be able to verify that addError is never called.
            NetworkAddressUtil spyUtil = spy(addressUtil);
            // WHEN
            String actual = spyUtil.safelyGetCanonicalLocalHostName();
            // THEN
            assertEquals(expectedHostName, actual, "The method should return the hostname provided by getCanonicalLocalHostName()");
            // Verify that no error was logged.
            verify(spyUtil, never()).addError(anyString(), any(Throwable.class));
        }
    }

    @Test
    void safelyGetCanonicalLocalHostName_returnsUnknownOnUnknownHostException() {
        // GIVEN
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(new UnknownHostException("host not found"));
            // WHEN
            String actual = addressUtil.safelyGetCanonicalLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual);
        }
    }

    @Test
    void safelyGetCanonicalLocalHostName_returnsUnknownOnSocketException() {
        // GIVEN
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(new SocketException("socket error"));
            // WHEN
            String actual = addressUtil.safelyGetCanonicalLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual);
        }
    }

    @Test
    void safelyGetCanonicalLocalHostName_returnsUnknownOnSecurityException() {
        // GIVEN
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(new SecurityException("security violation"));
            // WHEN
            String actual = addressUtil.safelyGetCanonicalLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual);
        }
    }

    /**
     * Parameterized test covering all exception types that {@code safelyGetCanonicalLocalHostName}
     * is expected to handle (UnknownHostException, SocketException, SecurityException).
     * For each exception the method must log an error and return {@link CoreConstants#UNKNOWN_LOCALHOST}.
     */
    @ParameterizedTest(name = "[{index}] throws {0}")
    @MethodSource("exceptionProvider")
    void safelyGetCanonicalLocalHostName_returnsUnknownOnException(Exception thrown) {
        // GIVEN
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getCanonicalLocalHostName).thenThrow(thrown);
            // Spy to capture the addError call.
            NetworkAddressUtil spyUtil = spy(addressUtil);
            // WHEN
            String actual = spyUtil.safelyGetCanonicalLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, actual, "When an exception is thrown the method must return UNKNOWN_LOCALHOST");
            // Verify that addError was called with the expected message and the exact exception.
            verify(spyUtil).addError(eq("Failed to get canonical local hostname"), same(thrown));
        }
    }
}
