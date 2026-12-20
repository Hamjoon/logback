package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.UnknownHostException;
import java.net.SocketException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import java.util.stream.Stream;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_safelyGetLocalHostName_Test {

    @Mock
    Context // mock Context required by the constructor
    mockContext;

    // instance under test (will be spied when needed)
    NetworkAddressUtil util;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh instance before each test.  It will be spied in the
        // error‑handling test to verify that addError(...) is invoked.
        util = new NetworkAddressUtil(mockContext);
    }

    /* -------------------------------------------------------------
     *  Checked exception handling – parameterized over the three types
     * ------------------------------------------------------------- */
    private static Stream<Exception> checkedExceptionsProvider() {
        return Stream.of(new UnknownHostException("simulated unknown host"), new SocketException("simulated socket failure"), new SecurityException("simulated security violation"));
    }

    @Test
    void safelyGetLocalHostName_returnsHostnameWhenNoException() throws Exception {
        // GIVEN – static method returns a known hostname
        try (MockedStatic<NetworkAddressUtil> staticMock = Mockito.mockStatic(NetworkAddressUtil.class)) {
            staticMock.when(NetworkAddressUtil::getLocalHostName).thenReturn("my-hostname.local");
            // WHEN
            String result = util.safelyGetLocalHostName();
            // THEN
            assertEquals("my-hostname.local", result, "When getLocalHostName() succeeds the exact hostname must be returned.");
            // No error should have been logged – verify via a spy
            NetworkAddressUtil spyUtil = spy(util);
            verify(spyUtil, never()).addError(anyString(), any(Throwable.class));
        }
    }

    @Test
    void safelyGetLocalHostName_returnsUnknownWhenExceptionThrown() throws Exception {
        // GIVEN – a static stub that throws an exception (could be any of the three caught types)
        try (MockedStatic<NetworkAddressUtil> staticMock = Mockito.mockStatic(NetworkAddressUtil.class)) {
            staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(new UnknownHostException("simulated failure"));
            // Spy the instance to capture the protected addError call
            NetworkAddressUtil spyUtil = spy(new NetworkAddressUtil(mockContext));
            // WHEN
            String result = spyUtil.safelyGetLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result, "When an exception occurs the method must return UNKNOWN_LOCALHOST.");
            // Verify that addError was invoked with the expected message and exception
            verify(spyUtil, times(1)).addError(eq("Failed to get local hostname"), any(UnknownHostException.class));
        }
    }

    @Test
    void safelyGetLocalHostName_returnsUnknownWhenSocketExceptionThrown() throws Exception {
        // GIVEN – a static stub that throws SocketException
        try (MockedStatic<NetworkAddressUtil> staticMock = Mockito.mockStatic(NetworkAddressUtil.class)) {
            staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(new SocketException("socket failure"));
            NetworkAddressUtil spyUtil = spy(new NetworkAddressUtil(mockContext));
            // WHEN
            String result = spyUtil.safelyGetLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
            verify(spyUtil, times(1)).addError(eq("Failed to get local hostname"), any(SocketException.class));
        }
    }

    @Test
    void safelyGetLocalHostName_returnsUnknownWhenSecurityExceptionThrown() throws Exception {
        // GIVEN – a static stub that throws SecurityException
        try (MockedStatic<NetworkAddressUtil> staticMock = Mockito.mockStatic(NetworkAddressUtil.class)) {
            staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(new SecurityException("security violation"));
            NetworkAddressUtil spyUtil = spy(new NetworkAddressUtil(mockContext));
            // WHEN
            String result = spyUtil.safelyGetLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
            verify(spyUtil, times(1)).addError(eq("Failed to get local hostname"), any(SecurityException.class));
        }
    }

    @ParameterizedTest(name = "checked exception {index}: {0}")
    @MethodSource("checkedExceptionsProvider")
    void safelyGetLocalHostName_returnsUnknownWhenCheckedExceptionThrown(Exception exception) {
        // GIVEN – static method throws the supplied checked exception
        try (MockedStatic<NetworkAddressUtil> staticMock = Mockito.mockStatic(NetworkAddressUtil.class)) {
            staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(exception);
            // Spy the instance to capture the protected addError call
            NetworkAddressUtil spyUtil = spy(new NetworkAddressUtil(mockContext));
            // WHEN
            String result = spyUtil.safelyGetLocalHostName();
            // THEN – fallback value
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result, "When a checked exception occurs the method must return UNKNOWN_LOCALHOST.");
            // AND – error logging must be performed with the correct message and exception type
            verify(spyUtil, times(1)).addError(eq("Failed to get local hostname"), same(exception));
        }
    }

    /* -------------------------------------------------------------
     *  Unchecked exception propagation
     * ------------------------------------------------------------- */
    @Test
    void safelyGetLocalHostName_propagatesIllegalArgumentException() {
        // GIVEN – static method throws an unchecked exception
        try (MockedStatic<NetworkAddressUtil> staticMock = Mockito.mockStatic(NetworkAddressUtil.class)) {
            staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(new IllegalArgumentException("illegal argument"));
            // WHEN / THEN – the unchecked exception must bubble up unchanged
            IllegalArgumentException thrown = assertThrows(IllegalArgumentException.class, () -> util.safelyGetLocalHostName(), "Unchecked IllegalArgumentException should not be caught.");
            assertEquals("illegal argument", thrown.getMessage());
        }
    }

    @Test
    void safelyGetLocalHostName_propagatesNullPointerException() {
        // GIVEN – static method throws another unchecked exception
        try (MockedStatic<NetworkAddressUtil> staticMock = Mockito.mockStatic(NetworkAddressUtil.class)) {
            staticMock.when(NetworkAddressUtil::getLocalHostName).thenThrow(new NullPointerException("null pointer"));
            // WHEN / THEN – the unchecked exception must bubble up unchanged
            NullPointerException thrown = assertThrows(NullPointerException.class, () -> util.safelyGetLocalHostName(), "Unchecked NullPointerException should not be caught.");
            assertEquals("null pointer", thrown.getMessage());
        }
    }
}
