package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.net.UnknownHostException;
import java.net.SocketException;

/**
 * Tests for {@link NetworkAddressUtil#safelyGetCanonicalLocalHostName()}.
 * The test covers both the successful path (no exception) and the failure
 * path (exception thrown) in a single @Test method as required.
 */
public class NetworkAddressUtil_safelyGetCanonicalLocalHostName_4_SBTest {

    @Test
    public void testSafelyGetCanonicalLocalHostName() throws Exception {
        // -------------------------------------------------
        // 1. Successful retrieval – the method should return the
        //    hostname supplied by the overridden getCanonicalLocalHostName()
        //    and must not record any errors.
        // -------------------------------------------------
        NetworkAddressUtil successUtil = new NetworkAddressUtil() {
            @Override
            protected String getCanonicalLocalHostName() throws UnknownHostException, SocketException {
                return "my-canonical-host";
            }
        };
        String successResult = successUtil.safelyGetCanonicalLocalHostName();
        assertEquals("my-canonical-host", successResult);
        assertEquals("No errors should be recorded on success", 0, successUtil.getErrorCount());

        // -------------------------------------------------
        // 2. Failure retrieval – the overridden method throws an
        //    UnknownHostException. The wrapper should catch the exception,
        //    log an error and return CoreConstants.UNKNOWN_LOCALHOST.
        // -------------------------------------------------
        NetworkAddressUtil failureUtil = new NetworkAddressUtil() {
            @Override
            protected String getCanonicalLocalHostName() throws UnknownHostException, SocketException {
                throw new UnknownHostException("forced failure for test");
            }
        };
        String failureResult = failureUtil.safelyGetCanonicalLocalHostName();
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, failureResult);
        assertEquals("Exactly one error should be recorded on failure", 1, failureUtil.getErrorCount());

        // Verify that the recorded error message contains the expected text.
        // ContextAwareBase stores error messages in a List<String> accessible via getErrorMessages().
        assertThat(
                "Error message should mention the failure to obtain the canonical hostname",
                failureUtil.getErrorMessages().get(0),
                Matchers.containsString("Failed to get canonical local hostname")
        );
    }
}
