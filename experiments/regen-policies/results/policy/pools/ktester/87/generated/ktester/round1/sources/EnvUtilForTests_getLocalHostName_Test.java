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

    /**
     * Mock for the static methods of {@link InetAddress}.
     */
    private MockedStatic<InetAddress> inetAddressMock;

    @BeforeEach
    void setupBeforeEach() {
        // Initialise a fresh mock for each test to avoid cross‑test interference.
        inetAddressMock = Mockito.mockStatic(InetAddress.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Close the static mock to restore the original behavior.
        if (inetAddressMock != null) {
            inetAddressMock.close();
        }
    }

    @Test
    void shouldReturnHostNameWhenInetAddressSucceeds() throws UnknownHostException {
        // GIVEN: a successful InetAddress lookup returning "my-host"
        InetAddress mockedInetAddress = mock(InetAddress.class);
        when(mockedInetAddress.getHostName()).thenReturn("my-host");
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(mockedInetAddress);
        // WHEN
        String result = EnvUtilForTests.getLocalHostName();
        // THEN
        assertEquals("my-host", result, "The host name should be returned unchanged");
    }

    @Test
    void shouldReturnNullWhenInetAddressThrowsUnknownHostException() throws UnknownHostException {
        // GIVEN: InetAddress#getLocalHost() throws UnknownHostException
        inetAddressMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException());
        // WHEN
        String result = EnvUtilForTests.getLocalHostName();
        // THEN
        assertNull(result, "When an UnknownHostException occurs the method should return null");
    }

    @Test
    void shouldReturnEmptyStringWhenHostNameIsEmpty() throws UnknownHostException {
        // GIVEN: getHostName() returns an empty string
        InetAddress mockedInetAddress = mock(InetAddress.class);
        when(mockedInetAddress.getHostName()).thenReturn("");
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(mockedInetAddress);
        // WHEN
        String result = EnvUtilForTests.getLocalHostName();
        // THEN
        assertEquals("", result, "An empty host name should be propagated unchanged");
    }

    @Test
    void shouldReturnNullWhenHostNameIsNull() throws UnknownHostException {
        // GIVEN: getHostName() returns null
        InetAddress mockedInetAddress = mock(InetAddress.class);
        when(mockedInetAddress.getHostName()).thenReturn(null);
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(mockedInetAddress);
        // WHEN
        String result = EnvUtilForTests.getLocalHostName();
        // THEN
        assertNull(result, "A null host name should be returned as null");
    }

    @Test
    void shouldReturnSpecialCharactersHostName() throws UnknownHostException {
        // GIVEN: getHostName() returns a string with Unicode and special characters
        String specialHost = "host_ß_测试";
        InetAddress mockedInetAddress = mock(InetAddress.class);
        when(mockedInetAddress.getHostName()).thenReturn(specialHost);
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(mockedInetAddress);
        // WHEN
        String result = EnvUtilForTests.getLocalHostName();
        // THEN
        assertEquals(specialHost, result, "The exact special‑character host name should be returned");
    }

    @Test
    void shouldReturnHostNameWithWhitespace() throws UnknownHostException {
        // GIVEN: getHostName() returns a string containing spaces
        String spacedHost = "my host";
        InetAddress mockedInetAddress = mock(InetAddress.class);
        when(mockedInetAddress.getHostName()).thenReturn(spacedHost);
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(mockedInetAddress);
        // WHEN
        String result = EnvUtilForTests.getLocalHostName();
        // THEN
        assertEquals(spacedHost, result, "Host names containing whitespace should be returned unchanged");
    }

    @Test
    void shouldPropagateSecurityException() {
        // GIVEN: InetAddress#getLocalHost() throws a SecurityException
        inetAddressMock.when(InetAddress::getLocalHost).thenThrow(new SecurityException("access denied"));
        // WHEN / THEN
        assertThrows(SecurityException.class, EnvUtilForTests::getLocalHostName, "SecurityException should propagate to the caller");
    }
}