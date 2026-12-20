package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.ErrorStatus;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.argThat;

/**
 * Fixed test for {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 *
 * <p>The original test tried to subclass {@code NetworkAddressUtil} and override
 * static methods, which is not possible. This version uses Mockito's ability to
 * mock static methods (available in Mockito 3.4+ with the inline mock maker) and
 * a mocked {@link Context}/ {@link StatusManager} to capture the error reporting
 * performed by {@code safelyGetLocalHostName()}.
 *
 * <p>The test verifies both the successful path (no error recorded) and the
 * failure path (error recorded with the expected message and exception type).
 */
@RunWith(MockitoJUnitRunner.class)
public class NetworkAddressUtil_safelyGetLocalHostName_3_SBTest {

    @Mock
    private Context mockContext;

    @Mock
    private StatusManager mockStatusManager;

    @Before
    public void setUp() {
        // Wire the mocked Context to return the mocked StatusManager.
        Mockito.when(mockContext.getStatusManager()).thenReturn(mockStatusManager);
        // Install the mocked Context into NetworkAddressUtil.
        NetworkAddressUtil.setContext(mockContext);
    }

    @Test
    public void testSafelyGetLocalHostName_successAndFailure() {
        // -------------------------------------------------
        // SUCCESS CASE – getLocalHostName() returns a name
        // -------------------------------------------------
        try (MockedStatic<NetworkAddressUtil> mocked = Mockito.mockStatic(NetworkAddressUtil.class,
                Mockito.CALLS_REAL_METHODS)) {
            // Mock the static helper that actually obtains the host name.
            mocked.when(NetworkAddressUtil::getLocalHostName).thenReturn("my-host");

            String result = NetworkAddressUtil.safelyGetLocalHostName();

            assertEquals("my-host", result);
            // No error should have been reported.
            Mockito.verifyNoInteractions(mockStatusManager);
        }

        // -------------------------------------------------
        // FAILURE CASE – getLocalHostName() throws an exception
        // -------------------------------------------------
        try (MockedStatic<NetworkAddressUtil> mocked = Mockito.mockStatic(NetworkAddressUtil.class,
                Mockito.CALLS_REAL_METHODS)) {
            // Simulate a failure that safelyGetLocalHostName() must handle.
            mocked.when(NetworkAddressUtil::getLocalHostName)
                  .thenThrow(new UnknownHostException("simulated failure"));

            String result = NetworkAddressUtil.safelyGetLocalHostName();

            // The fallback constant should be returned.
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, result);

            // Verify that an error was recorded with the expected message and exception.
            Mockito.verify(mockStatusManager).add(argThat((Status s) ->
                    s instanceof ErrorStatus &&
                    "Failed to get local hostname".equals(s.getMessage()) &&
                    s.getThrowable() instanceof UnknownHostException));
        }
    }
}
