package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import static org.junit.jupiter.api.Assertions.*;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_getLocalHostName_Test {

    @Test
    void getLocalHostName_returnsHostName_whenInetAddressSucceeds() throws UnknownHostException {
        // GIVEN
        String expectedHostName = "test-host";
        InetAddress mockInetAddress = mock(InetAddress.class);
        when(mockInetAddress.getHostName()).thenReturn(expectedHostName);
        try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
            // Mock the static call InetAddress.getLocalHost() to return our mock instance.
            inetMock.when(InetAddress::getLocalHost).thenReturn(mockInetAddress);
            // WHEN
            String actual = EnvUtilForTests.getLocalHostName();
            // THEN
            assertEquals(expectedHostName, actual, "The method should return the host name supplied by InetAddress.getLocalHost()");
        }
    }

    @Test
    void getLocalHostName_returnsNull_whenInetAddressThrowsUnknownHostException() throws UnknownHostException {
        // GIVEN
        try (MockedStatic<InetAddress> inetMock = Mockito.mockStatic(InetAddress.class)) {
            // Force the static call to throw the exception.
            inetMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("host unknown"));
            // WHEN
            String actual = EnvUtilForTests.getLocalHostName();
            // THEN
            assertNull(actual, "The method should return null when InetAddress.getLocalHost() throws UnknownHostException");
        }
    }
}
