package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;

/**
 * Tests for {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.
 */
public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_SBTest {

    @Test
    public void testSafelyGetCanonicalLocalHostName() {
        // -----------------------------------------------------------------
        // SUCCESS CASE
        // -----------------------------------------------------------------
        // create a real instance (the constructor requires a Context)
        NetworkAddressUtil successUtil = new NetworkAddressUtil(Mockito.mock(Context.class));

        // mock the static method that is called inside safelyGetCanonicalLocalHostName()
        try (MockedStatic<NetworkAddressUtil> mocked = Mockito.mockStatic(NetworkAddressUtil.class)) {
            mocked.when(NetworkAddressUtil::getCanonicalLocalHostName).thenReturn("my-host");

            String successResult = successUtil.safelyGetCanonicalLocalHostName();
            assertEquals("my-host", successResult);
        }

        // -----------------------------------------------------------------
        // FAILURE CASE – force an UnknownHostException
        // -----------------------------------------------------------------
        // we spy the instance so that we can verify that addError(...) is invoked
        NetworkAddressUtil failingUtil = Mockito.spy(new NetworkAddressUtil(Mockito.mock(Context.class)));

        try (MockedStatic<NetworkAddressUtil> mocked = Mockito.mockStatic(NetworkAddressUtil.class)) {
            mocked.when(NetworkAddressUtil::getCanonicalLocalHostName)
                  .thenThrow(new UnknownHostException("forced failure"));

            String failureResult = failingUtil.safelyGetCanonicalLocalHostName();
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, failureResult);
        }

        // Verify that an error was logged via addError(...)
        Mockito.verify(failingUtil).addError(
                eq("Failed to get canonical local hostname"),
                any(UnknownHostException.class));
    }
}
