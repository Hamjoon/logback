package ch.qos.logback.core.util;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.net.SocketException;
import java.net.UnknownHostException;
import java.util.function.Supplier;

import static org.junit.Assert.*;

public class NetworkAddressUtil_safelyGetLocalHostName_3_SBTest {

    /**
     * Tests {@link NetworkAddressUtil#safelyGetLocalHostName()} for both the successful
     * path (no exception) and the error path (exception thrown). The test uses a
     * concrete subclass that overrides {@code getLocalHostName()} and {@code addError()}
     * so that we can control the behaviour and capture any error reporting.
     */
    @Test
    public void testSafelyGetLocalHostName() {
        // ---------- SUCCESS CASE ----------
        TestNetworkAddressUtil successUtil = new TestNetworkAddressUtil(() -> "my-host");
        String successResult = successUtil.safelyGetLocalHostName();

        // The method should return the hostname supplied by the overridden getLocalHostName()
        assertEquals("my-host", successResult);
        // No error should have been recorded
        assertNull("No error should be recorded on success", successUtil.errorMessage);
        assertNull("No throwable should be recorded on success", successUtil.errorThrowable);

        // ---------- FAILURE CASE ----------
        TestNetworkAddressUtil failureUtil = new TestNetworkAddressUtil(() -> {
            // Simulate a failure that would be caught by safelyGetLocalHostName()
            throw new UnknownHostException("simulated failure");
        });
        String failureResult = failureUtil.safelyGetLocalHostName();

        // The method should fall back to the constant UNKNOWN_LOCALHOST
        assertEquals(CoreConstants.UNKNOWN_LOCALHOST, failureResult);
        // An error must have been recorded with the expected message and exception type
        assertEquals("Failed to get local hostname", failureUtil.errorMessage);
        assertNotNull("Throwable should be recorded on failure", failureUtil.errorThrowable);
        assertTrue("Throwable should be an UnknownHostException",
                failureUtil.errorThrowable instanceof UnknownHostException);
    }

    /**
     * A concrete subclass of {@link NetworkAddressUtil} that allows us to inject
     * custom behaviour for {@code getLocalHostName()} and capture calls to {@code addError()}.
     */
    private static class TestNetworkAddressUtil extends NetworkAddressUtil {
        private final Supplier<String> hostnameSupplier;
        String errorMessage;
        Throwable errorThrowable;

        TestNetworkAddressUtil(Supplier<String> hostnameSupplier) {
            this.hostnameSupplier = hostnameSupplier;
        }

        @Override
        protected String getLocalHostName() throws UnknownHostException, SocketException, SecurityException {
            // Delegate to the supplied lambda; it may return a name or throw an exception.
            return hostnameSupplier.get();
        }

        @Override
        public void addError(String msg, Throwable ex) {
            // Capture the error details for assertions.
            this.errorMessage = msg;
            this.errorThrowable = ex;
        }
    }
}
