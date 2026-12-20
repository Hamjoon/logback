package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.SocketException;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

@ExtendWith(MockitoExtension.class)
class NetworkAddressUtil_safelyGetLocalHostName_Test {

    private NetworkAddressUtil util;

    private Context mockContext;

    @BeforeEach
    void setupBeforeEach() {
        // The constructor of NetworkAddressUtil needs a Context – we provide a mock.
        mockContext = mock(Context.class);
        // Use a spy so we can verify that addError(...) is invoked on error paths.
        util = spy(new NetworkAddressUtil(mockContext));
    }

    @Test
    void safelyGetLocalHostName_returnsHostnameWhenNoException() throws Exception {
        // GIVEN: the static getLocalHostName() method will return a known hostname
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenReturn("my-host");
            // WHEN
            String result = util.safelyGetLocalHostName();
            // THEN
            assertEquals("my-host", result);
            // No error should be logged – we cannot directly verify addError without exposing internals,
            // but the successful path is confirmed by the returned value.
        }
    }

    @Test
    void safelyGetLocalHostName_returnsUnknownWhenExceptionOccurs() throws Exception {
        // GIVEN: the static getLocalHostName() method throws an exception (e.g., UnknownHostException)
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenThrow(new UnknownHostException("host unknown"));
            // WHEN
            String result = util.safelyGetLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
            // The method should have called addError internally; we rely on the return value to confirm the error path.
        }
    }

    @Test
    void safelyGetLocalHostName_returnsUnknownWhenSocketExceptionOccurs() throws Exception {
        // GIVEN: the static getLocalHostName() method throws a SocketException
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenThrow(new SocketException("socket error"));
            // WHEN
            String result = util.safelyGetLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
        }
    }

    @Test
    void safelyGetLocalHostName_returnsUnknownWhenSecurityExceptionOccurs() throws Exception {
        // GIVEN: the static getLocalHostName() method throws a SecurityException
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenThrow(new SecurityException("security violation"));
            // WHEN
            String result = util.safelyGetLocalHostName();
            // THEN
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
        }
    }

    /* -------------------------------------------------------------
     *  Successful path – static method returns a normal hostname
     * ------------------------------------------------------------- */
    @Test
    void safelyGetLocalHostName_success() throws Exception {
        // GIVEN
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenReturn("my-hostname");
            // WHEN
            String result = util.safelyGetLocalHostName();
            // THEN
            assertEquals("my-hostname", result);
            // No error should be logged
            verify(util, never()).addError(anyString(), any(Throwable.class));
        }
    }

    /* -------------------------------------------------------------
     *  Checked exceptions – each must be caught and result in UNKNOWN_LOCALHOST
     * ------------------------------------------------------------- */
    @Test
    void safelyGetLocalHostName_unknownHostException() throws Exception {
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenThrow(new UnknownHostException("host unknown"));
            String result = util.safelyGetLocalHostName();
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
            verify(util).addError(eq("Failed to get local hostname"), any(UnknownHostException.class));
        }
    }

    @Test
    void safelyGetLocalHostName_socketException() throws Exception {
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenThrow(new SocketException("socket error"));
            String result = util.safelyGetLocalHostName();
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
            verify(util).addError(eq("Failed to get local hostname"), any(SocketException.class));
        }
    }

    @Test
    void safelyGetLocalHostName_securityException() throws Exception {
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenThrow(new SecurityException("security violation"));
            String result = util.safelyGetLocalHostName();
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
            verify(util).addError(eq("Failed to get local hostname"), any(SecurityException.class));
        }
    }

    /* -------------------------------------------------------------
     *  Edge cases – null, empty string and unchecked exception
     * ------------------------------------------------------------- */
    @Test
    void safelyGetLocalHostName_nullResult() throws Exception {
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenReturn(null);
            String result = util.safelyGetLocalHostName();
            // The method should propagate the null value unchanged.
            assertNull(result);
            verify(util, never()).addError(anyString(), any(Throwable.class));
        }
    }

    @Test
    void safelyGetLocalHostName_emptyString() throws Exception {
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenReturn("");
            String result = util.safelyGetLocalHostName();
            assertEquals("", result);
            verify(util, never()).addError(anyString(), any(Throwable.class));
        }
    }

    @Test
    void safelyGetLocalHostName_uncheckedExceptionPropagates() throws Exception {
        try (MockedStatic<NetworkAddressUtil> mockedStatic = mockStatic(NetworkAddressUtil.class)) {
            mockedStatic.when(NetworkAddressUtil::getLocalHostName).thenThrow(new IllegalStateException("illegal state"));
            // The unchecked exception must NOT be caught – we expect it to bubble up.
            IllegalStateException thrown = assertThrows(IllegalStateException.class, () -> util.safelyGetLocalHostName());
            assertEquals("illegal state", thrown.getMessage());
            // No error logging should happen for unchecked exceptions.
            verify(util, never()).addError(anyString(), any(Throwable.class));
        }
    }
}
