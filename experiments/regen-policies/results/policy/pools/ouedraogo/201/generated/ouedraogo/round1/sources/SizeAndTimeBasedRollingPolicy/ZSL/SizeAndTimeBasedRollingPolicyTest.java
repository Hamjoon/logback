package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link SizeAndTimeBasedRollingPolicy}.
 *
 * The tests focus on the {@code start()} method which contains the
 * core logic of the class, as well as the simple setter and {@code toString()}
 * implementation.
 *
 * A small concrete subclass {@code TestableSizeAndTimeBasedRollingPolicy}
 * is used to expose the protected {@code isUnboundedTotalSizeCap()} method
 * and to capture the messages that are sent to {@code addError} /
 * {@code addInfo}.  No external mocking frameworks are required – the
 * test builds real objects using only the public API that is visible in the
 * supplied source code.
 */
public class SizeAndTimeBasedRollingPolicyTest {

    /**
     * Concrete testable subclass that:
     * <ul>
     *   <li>allows us to control the return value of {@code isUnboundedTotalSizeCap()}</li>
     *   <li>captures the last error/info message sent via {@code addError}/{@code addInfo}</li>
     * </ul>
     */
    private static class TestableSizeAndTimeBasedRollingPolicy<E>
            extends SizeAndTimeBasedRollingPolicy<E> {

        // control flag for the protected method
        private boolean unboundedTotalSizeCap = true;

        // captured messages
        private String lastErrorMessage;
        private String lastInfoMessage;

        @Override
        protected boolean isUnboundedTotalSizeCap() {
            return unboundedTotalSizeCap;
        }

        void setUnboundedTotalSizeCap(boolean unbounded) {
            this.unboundedTotalSizeCap = unbounded;
        }

        @Override
        public void addError(String msg) {
            this.lastErrorMessage = msg;
        }

        @Override
        public void addInfo(String msg) {
            this.lastInfoMessage = msg;
        }

        String getLastErrorMessage() {
            return lastErrorMessage;
        }

        String getLastInfoMessage() {
            return lastInfoMessage;
        }
    }

    /**
     * Helper that creates a freshly configured policy instance ready for
     * {@code start()}.  The minimal configuration required by the parent
     * {@code TimeBasedRollingPolicy} is a file name pattern; we use a simple
     * pattern that never triggers compression.
     */
    private TestableSizeAndTimeBasedRollingPolicy<Object> createPolicy() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = new TestableSizeAndTimeBasedRollingPolicy<>();
        // a minimal (but valid) file name pattern – the exact value is not important for the tests
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
        return policy;
    }

    @Test
    public void start_withoutMaxFileSize_reportsErrorAndDoesNotStart() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();

        // deliberately *not* calling setMaxFileSize()
        policy.start();

        // the policy must not be marked as started
        assertFalse("Policy should not be started when maxFileSize is missing", policy.isStarted());

        // an appropriate error message must have been recorded
        assertNotNull("Error message must be recorded", policy.getLastErrorMessage());
        assertTrue("Error should mention 'maxFileSize'",
                policy.getLastErrorMessage().contains("maxFileSize"));
    }

    @Test
    public void start_withValidMaxFileSize_andUnboundedTotalSizeCap_startsSuccessfully() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();

        // configure a realistic max file size
        FileSize maxSize = FileSize.valueOf("10KB");
        policy.setMaxFileSize(maxSize);

        // make the total‑size‑cap check irrelevant (unbounded)
        policy.setUnboundedTotalSizeCap(true);

        policy.start();

        // the policy should be started
        assertTrue("Policy should be started when configuration is valid", policy.isStarted());

        // an informational message about the archive limit must be present
        String info = policy.getLastInfoMessage();
        assertNotNull("Info message must be recorded", info);
        assertTrue("Info should contain the configured maxFileSize",
                info.contains(maxSize.toString()));
    }

    @Test
    public void start_whenTotalSizeCapSmallerThanMaxFileSize_reportsErrorAndDoesNotStart() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();

        // set a max file size of 10KB
        FileSize maxSize = FileSize.valueOf("10KB");
        policy.setMaxFileSize(maxSize);

        // make the total‑size‑cap check *bounded* and set a smaller cap (5KB)
        policy.setUnboundedTotalSizeCap(false);
        policy.setTotalSizeCap(FileSize.valueOf("5KB"));

        policy.start();

        // should not be started
        assertFalse("Policy must not start when totalSizeCap < maxFileSize", policy.isStarted());

        // verify the specific error message
        String err = policy.getLastErrorMessage();
        assertNotNull("Error message must be recorded", err);
        assertTrue("Error should mention 'totalSizeCap' and 'maxFileSize'",
                err.contains("totalSizeCap") && err.contains("maxFileSize"));
    }

    @Test
    public void setMaxFileSize_assignsValueCorrectly() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();

        FileSize size = FileSize.valueOf("123KB");
        policy.setMaxFileSize(size);

        // Use reflection to read the private field (since there is no getter)
        try {
            java.lang.reflect.Field field = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
            field.setAccessible(true);
            FileSize actual = (FileSize) field.get(policy);
            assertEquals("maxFileSize field should contain the value set via setter", size, actual);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Reflection failed while verifying maxFileSize: " + e.getMessage());
        }
    }

    @Test
    public void toString_returnsClassNameAndHashCode() {
        TestableSizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();

        String s = policy.toString();

        assertNotNull("toString should not return null", s);
        assertTrue("toString should contain the class name",
                s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // the part after '@' must be the hash code of the instance
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertEquals("Hash code part of toString must match Object.hashCode()",
                Integer.toHexString(System.identityHashCode(policy)), hashPart);
    }
}
