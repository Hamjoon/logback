package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.UnknownHostException;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

/**
 * Tests for {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_SBDTest {

    @Test
    public void testSafelyGetLocalHostName() throws Exception {
        // -----------------------------------------------------------------
        // 1. Successful path – getLocalHostName() returns a valid host name.
        // -----------------------------------------------------------------
        Context mockContext = Mockito.mock(Context.class);
        NetworkAddressUtil successUtil = Mockito.spy(new NetworkAddressUtil(mockContext));
        doReturn("my-test-host").when(successUtil).getLocalHostName();

        String successResult = successUtil.safelyGetLocalHostName();
        assertEquals("my-test-host", successResult);

        // -----------------------------------------------------------------
        // 2. Failure path – getLocalHostName() throws an exception.
        //    The method should log the error and return UNKNOWN_LOCALHOST.
        // -----------------------------------------------------------------
        NetworkAddressUtil failureUtil = Mockito.spy(new NetworkAddressUtil(mockContext));
        doThrow(new UnknownHostException("simulated failure"))
                .when(failureUtil).getLocalHostName();

        String failureResult = failureUtil.safelyGetLocalHostName();
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, failureResult);

        // Verify that the error was reported via addError(String, Throwable)
        verify(failureUtil).addError(Mockito.eq("Failed to get local hostname"),
                Mockito.any(Throwable.class));
    }
}
