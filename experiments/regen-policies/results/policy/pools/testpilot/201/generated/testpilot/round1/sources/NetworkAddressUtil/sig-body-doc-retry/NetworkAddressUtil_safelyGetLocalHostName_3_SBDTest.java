package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_SBDTest {

    @Test
    public void testSafelyGetLocalHostName() throws Exception {
        // Mock Context required by the NetworkAddressUtil constructor
        Context mockContext = Mockito.mock(Context.class);

        // Create a spy so we can stub getLocalHostName()
        NetworkAddressUtil util = Mockito.spy(new NetworkAddressUtil(mockContext));

        // Ensure the context is set (constructor already did it, but keep for clarity)
        util.setContext(mockContext);

        // --------------------------------------------------------------------
        // 1. Normal path – getLocalHostName() returns a host name
        // --------------------------------------------------------------------
        Mockito.doReturn("my-test-host").when(util).getLocalHostName();

        String normalResult = util.safelyGetLocalHostName();
        assertEquals("my-test-host", normalResult);

        // No error should have been logged
        Mockito.verify(util, Mockito.never())
               .addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // --------------------------------------------------------------------
        // 2. Exceptional path – getLocalHostName() throws an exception
        // --------------------------------------------------------------------
        Mockito.doThrow(new java.net.UnknownHostException("simulated failure"))
               .when(util).getLocalHostName();

        String errorResult = util.safelyGetLocalHostName();
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, errorResult);

        // Verify that an error was recorded
        Mockito.verify(util, Mockito.times(1))
               .addError(Mockito.eq("Failed to get local hostname"),
                         Mockito.any(Throwable.class));
    }
}
