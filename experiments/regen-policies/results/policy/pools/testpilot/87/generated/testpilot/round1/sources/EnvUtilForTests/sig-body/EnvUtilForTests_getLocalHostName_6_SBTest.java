package ch.qos.logback.core.testUtil;

import ch.qos.logback.core.testUtil.EnvUtilForTests;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.InetAddress;
import java.net.UnknownHostException;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

public class EnvUtilForTests_getLocalHostName_6_SBTest {

    @Test
    public void testGetLocalHostName() {
        // -----------------------------------------------------------------
        // Scenario 1: InetAddress.getLocalHost() returns a valid host name.
        // -----------------------------------------------------------------
        String expectedHostName = "test-host";
        InetAddress mockInetAddress = Mockito.mock(InetAddress.class);
        Mockito.when(mockInetAddress.getHostName()).thenReturn(expectedHostName);

        try (MockedStatic<InetAddress> mockedInet = Mockito.mockStatic(InetAddress.class)) {
            mockedInet.when(InetAddress::getLocalHost).thenReturn(mockInetAddress);
            String actualHostName = EnvUtilForTests.getLocalHostName();
            assertEquals("The returned host name should match the stubbed value.", expectedHostName, actualHostName);
        }

        // -----------------------------------------------------------------
        // Scenario 2: InetAddress.getLocalHost() throws UnknownHostException.
        // -----------------------------------------------------------------
        try (MockedStatic<InetAddress> mockedInet = Mockito.mockStatic(InetAddress.class)) {
            mockedInet.when(InetAddress::getLocalHost).thenThrow(new UnknownHostException("simulated failure"));
            String actualHostName = EnvUtilForTests.getLocalHostName();
            assertNull("When an UnknownHostException occurs, the method should return null.", actualHostName);
        }
    }
}
