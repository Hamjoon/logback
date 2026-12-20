package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.Context;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import java.net.UnknownHostException;

public class NetworkAddressUtil_safelyGetLocalHostName_3_SBTest {

    @Test
    public void testSafelyGetLocalHostName() throws Exception {
        // ----- success path -------------------------------------------------
        Context mockContextSuccess = Mockito.mock(Context.class);
        NetworkAddressUtil successUtil = Mockito.spy(new NetworkAddressUtil(mockContextSuccess));
        // stub the protected getLocalHostName() to return a known value
        Mockito.doReturn("myhost").when(successUtil).getLocalHostName();

        String successResult = successUtil.safelyGetLocalHostName();
        assertEquals("myhost", successResult);
        // no error should have been logged
        Mockito.verify(successUtil, Mockito.never())
               .addError(Mockito.anyString(), Mockito.any(Throwable.class));

        // ----- failure path -------------------------------------------------
        Context mockContextFailure = Mockito.mock(Context.class);
        NetworkAddressUtil failureUtil = Mockito.spy(new NetworkAddressUtil(mockContextFailure));
        // force getLocalHostName() to throw an exception
        Mockito.doThrow(new UnknownHostException("forced failure"))
               .when(failureUtil).getLocalHostName();

        String failureResult = failureUtil.safelyGetLocalHostName();
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, failureResult);
        // verify that addError was invoked with the expected message
        Mockito.verify(failureUtil).addError(
                Mockito.eq("Failed to get local hostname"),
                Mockito.any(Throwable.class));
    }
}
