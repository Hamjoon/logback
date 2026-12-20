package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.UnknownHostException;

import static org.junit.Assert.assertEquals;

public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_SBTest {

    @Test
    public void testSafelyGetCanonicalLocalHostName() throws Exception {
        // ----- SUCCESS CASE -----
        // Spy a fresh instance and force getCanonicalLocalHostName() to return a known value.
        NetworkAddressUtil utilSuccess = Mockito.spy(new NetworkAddressUtil());
        Mockito.doReturn("myhost.example.com")
               .when(utilSuccess).getCanonicalLocalHostName();

        String successResult = utilSuccess.safelyGetCanonicalLocalHostName();
        assertEquals("myhost.example.com", successResult);

        // ----- FAILURE CASE -----
        // Spy another instance and force getCanonicalLocalHostName() to throw an exception.
        NetworkAddressUtil utilFailure = Mockito.spy(new NetworkAddressUtil());
        UnknownHostException forcedException = new UnknownHostException("forced failure");
        Mockito.doThrow(forcedException)
               .when(utilFailure).getCanonicalLocalHostName();

        String failureResult = utilFailure.safelyGetCanonicalLocalHostName();
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, failureResult);

        // Verify that the error was reported via addError(...)
        Mockito.verify(utilFailure).addError(
                Mockito.eq("Failed to get canonical local hostname"),
                Mockito.eq(forcedException));
    }
}
