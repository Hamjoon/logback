package ch.qos.logback.core.util;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import org.mockito.Mockito;

import java.net.SocketException;
import java.net.UnknownHostException;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;

/**
 * Tests for {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.
 */
public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_SBTest {

    /**
     * Helper subclass that lets us control the behaviour of {@code getCanonicalLocalHostName()}.
     */
    private static class TestNetworkAddressUtil extends NetworkAddressUtil {
        private final String returnValue;
        private final Exception exceptionToThrow;

        TestNetworkAddressUtil(String returnValue, Exception exceptionToThrow) {
            this.returnValue = returnValue;
            this.exceptionToThrow = exceptionToThrow;
        }

        @Override
        protected String getCanonicalLocalHostName()
                throws UnknownHostException, SocketException, SecurityException {
            if (exceptionToThrow != null) {
                if (exceptionToThrow instanceof UnknownHostException) {
                    throw (UnknownHostException) exceptionToThrow;
                } else if (exceptionToThrow instanceof SocketException) {
                    throw (SocketException) exceptionToThrow;
                } else if (exceptionToThrow instanceof SecurityException) {
                    throw (SecurityException) exceptionToThrow;
                } else {
                    // Should never happen in this test
                    throw new RuntimeException(exceptionToThrow);
                }
            }
            return returnValue;
        }
    }

    @Test
    public void testSafelyGetCanonicalLocalHostName() {
        // ----- SUCCESS CASE -------------------------------------------------
        TestNetworkAddressUtil successUtil = new TestNetworkAddressUtil("my-host", null);
        successUtil.setContext(Mockito.mock(Context.class));

        String successResult = successUtil.safelyGetCanonicalLocalHostName();
        assertEquals("my-host", successResult);

        // ----- FAILURE CASE -------------------------------------------------
        // Force an UnknownHostException to be thrown
        TestNetworkAddressUtil failingUtil = Mockito.spy(
                new TestNetworkAddressUtil(null, new UnknownHostException("forced failure")));
        failingUtil.setContext(Mockito.mock(Context.class));

        String failureResult = failingUtil.safelyGetCanonicalLocalHostName();
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, failureResult);

        // Verify that an error was logged via addError(...)
        Mockito.verify(failingUtil).addError(
                eq("Failed to get canonical local hostname"),
                any(UnknownHostException.class));
    }
}
