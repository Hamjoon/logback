package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import java.net.UnknownHostException;

import static org.junit.Assert.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

public class NetworkAddressUtil_safelyGetLocalHostName_3_SBTest {

    @Test
    public void testSafelyGetLocalHostName() throws Exception {
        // ----- Normal path: getLocalHostName returns a value -----
        Context mockContext = mock(Context.class);
        NetworkAddressUtil normalUtil = spy(new NetworkAddressUtil());
        normalUtil.setContext(mockContext);

        try (MockedStatic<NetworkAddressUtil> mocked = mockStatic(NetworkAddressUtil.class)) {
            mocked.when(NetworkAddressUtil::getLocalHostName).thenReturn("my-test-host");

            String normalResult = normalUtil.safelyGetLocalHostName();
            assertEquals("my-test-host", normalResult);
            // No error should be logged
            verify(normalUtil, never()).addError(anyString(), any(Throwable.class));
        }

        // ----- Exceptional path: getLocalHostName throws UnknownHostException -----
        NetworkAddressUtil exceptionUtil = spy(new NetworkAddressUtil());
        exceptionUtil.setContext(mockContext);

        try (MockedStatic<NetworkAddressUtil> mocked = mockStatic(NetworkAddressUtil.class)) {
            mocked.when(NetworkAddressUtil::getLocalHostName)
                  .thenThrow(new UnknownHostException("simulated failure"));

            String exceptionResult = exceptionUtil.safelyGetLocalHostName();
            assertEquals(CoreConstants.UNKNOWN_LOCALHOST, exceptionResult);
            // An error should be logged with the expected message and exception type
            verify(exceptionUtil, times(1))
                    .addError(eq("Failed to get local hostname"), any(UnknownHostException.class));
        }
    }
}
