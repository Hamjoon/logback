package ch.qos.logback.core.testUtil;

import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.MockedStatic;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import java.net.InetAddress;
import java.net.UnknownHostException;
import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EnvUtilForTests_getLocalHostName_Test {

    /**
     * Mocked static for {@link InetAddress}.
     */
    private MockedStatic<InetAddress> inetAddressMock;

    @BeforeEach
    void setupBeforeEach() {
        // Create a fresh static mock for each test to avoid cross‑test interference.
        inetAddressMock = Mockito.mockStatic(InetAddress.class);
    }

    @AfterEach
    void teardownAfterEach() {
        // Release the static mock so the original behavior is restored.
        if (inetAddressMock != null) {
            inetAddressMock.close();
        }
    }

    @Test
    void getLocalHostName_returnsHostName_whenInetAddressProvidesIt() throws UnknownHostException {
        // GIVEN a fake InetAddress that returns a non‑null host name
        InetAddress fakeInet = Mockito.mock(InetAddress.class);
        String expectedHostName = "my-host";
        Mockito.when(fakeInet.getHostName()).thenReturn(expectedHostName);
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(fakeInet);
        // WHEN the method under test is invoked
        String actual = EnvUtilForTests.getLocalHostName();
        // THEN the host name is forwarded unchanged
        assertEquals(expectedHostName, actual, "The method should return the host name supplied by InetAddress");
    }

    @Test
    void getLocalHostName_returnsNull_whenInetAddressThrowsUnknownHostException() throws UnknownHostException {
        // GIVEN InetAddress.getLocalHost() throws the checked exception we handle
        inetAddressMock.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("simulated"));
        // WHEN the method under test is invoked
        String actual = EnvUtilForTests.getLocalHostName();
        // THEN the method returns null as per its contract
        assertNull(actual, "The method should return null when InetAddress.getLocalHost() throws UnknownHostException");
    }

    @Test
    void getLocalHostName_propagatesSecurityException_fromGetLocalHost() {
        // GIVEN a SecurityException is thrown by InetAddress.getLocalHost()
        inetAddressMock.when(InetAddress::getLocalHost).thenThrow(new SecurityException("restricted access"));
        // WHEN/THEN the exception must propagate unchanged
        assertThrows(SecurityException.class, () -> EnvUtilForTests.getLocalHostName(), "SecurityException should propagate out of getLocalHostName()");
    }

    @Test
    void getLocalHostName_returnsNull_whenHostNameIsNull() throws UnknownHostException {
        // GIVEN an InetAddress whose getHostName() returns null
        InetAddress fakeInet = Mockito.mock(InetAddress.class);
        Mockito.when(fakeInet.getHostName()).thenReturn(null);
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(fakeInet);
        // WHEN the method is called
        String actual = EnvUtilForTests.getLocalHostName();
        // THEN null is forwarded
        assertNull(actual, "When InetAddress.getHostName() returns null, the method should forward that null");
    }

    @Test
    void getLocalHostName_returnsEmptyString_whenHostNameIsEmpty() throws UnknownHostException {
        // GIVEN an InetAddress whose getHostName() returns an empty string
        InetAddress fakeInet = Mockito.mock(InetAddress.class);
        Mockito.when(fakeInet.getHostName()).thenReturn("");
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(fakeInet);
        // WHEN the method is called
        String actual = EnvUtilForTests.getLocalHostName();
        // THEN the empty string is returned unchanged
        assertEquals("", actual, "When InetAddress.getHostName() returns an empty string, the method should return it unchanged");
    }

    @Test
    void getLocalHostName_propagatesSecurityException_fromGetHostName() throws UnknownHostException {
        // GIVEN an InetAddress whose getHostName() throws SecurityException
        InetAddress fakeInet = Mockito.mock(InetAddress.class);
        Mockito.when(fakeInet.getHostName()).thenThrow(new SecurityException("restricted host name"));
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(fakeInet);
        // WHEN/THEN the SecurityException must propagate
        assertThrows(SecurityException.class, () -> EnvUtilForTests.getLocalHostName(), "SecurityException from getHostName() should propagate out of getLocalHostName()");
    }

    @Test
    void getLocalHostName_propagatesNullPointerException_whenInetAddressIsNull() {
        // GIVEN InetAddress.getLocalHost() returns null (simulating a programming error)
        inetAddressMock.when(InetAddress::getLocalHost).thenReturn(null);
        // WHEN/THEN a NullPointerException is expected because the code dereferences the null
        assertThrows(NullPointerException.class, () -> EnvUtilForTests.getLocalHostName(), "A null InetAddress should cause a NullPointerException to propagate");
    }

    @Test
    void getLocalHostName_propagatesRuntimeException_whenInetAddressThrowsRuntimeException() {
        // GIVEN InetAddress.getLocalHost() throws an unchecked exception (e.g., IllegalArgumentException)
        inetAddressMock.when(InetAddress::getLocalHost).thenThrow(new IllegalArgumentException("bad argument"));
        // WHEN/THEN the unchecked exception must propagate unchanged
        assertThrows(IllegalArgumentException.class, () -> EnvUtilForTests.getLocalHostName(), "Unchecked RuntimeException should propagate out of getLocalHostName()");
    }
}
