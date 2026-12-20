package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.MockedStatic;
import org.mockito.junit.MockitoJUnitRunner;

import java.net.UnknownHostException;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mockStatic;

/**
 * Tests for {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 * The test covers both the successful retrieval of the host name
 * and the fallback to {@link CoreConstants#UNKNOWN_LOCALHOST}
 * when an exception is thrown.
 */
@RunWith(MockitoJUnitRunner.class)
public class NetworkAddressUtil_safelyGetLocalHostName_3_SBTest {

    @Test
    public void testSafelyGetLocalHostName_success() {
        try (MockedStatic<NetworkAddressUtil> mocked = mockStatic(NetworkAddressUtil.class)) {
            // Simulate a normal hostname resolution.
            mocked.when(NetworkAddressUtil::getLocalHostName).thenReturn("my-test-host");

            String result = NetworkAddressUtil.safelyGetLocalHostName();
            assertEquals("my-test-host", result);
        }
    }

    @Test
    public void testSafelyGetLocalHostName_failure() {
        try (MockedStatic<NetworkAddressUtil> mocked = mockStatic(NetworkAddressUtil.class)) {
            // Simulate a failure during hostname resolution.
            mocked.when(NetworkAddressUtil::getLocalHostName)
                  .thenThrow(new UnknownHostException("forced failure for test"));

            String result = NetworkAddressUtil.safelyGetLocalHostName();
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);
        }
    }
}
