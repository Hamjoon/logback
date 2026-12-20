package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import java.net.UnknownHostException;

/**
 * Tests for {@link NetworkAddressUtil#safelyGetLocalHostName()}.
 * The test covers both the successful retrieval of the host name
 * and the fallback to {@link CoreConstants#UNKNOWN_LOCALHOST}
 * when an exception is thrown.
 */
public class NetworkAddressUtil_safelyGetLocalHostName_3_SBTest {

    @Test
    public void testSafelyGetLocalHostName() {
        // ----- Success scenario -------------------------------------------------
        NetworkAddressUtil successUtil = new NetworkAddressUtil() {
            @Override
            protected String getLocalHostName() {
                // Simulate a normal hostname resolution.
                return "my-test-host";
            }
        };
        String successResult = successUtil.safelyGetLocalHostName();
        assertEquals("my-test-host", successResult);

        // ----- Failure scenario -------------------------------------------------
        NetworkAddressUtil failureUtil = new NetworkAddressUtil() {
            @Override
            protected String getLocalHostName() throws UnknownHostException {
                // Simulate a failure during hostname resolution.
                throw new UnknownHostException("forced failure for test");
            }
        };
        String failureResult = failureUtil.safelyGetLocalHostName();
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, failureResult);
    }
}
