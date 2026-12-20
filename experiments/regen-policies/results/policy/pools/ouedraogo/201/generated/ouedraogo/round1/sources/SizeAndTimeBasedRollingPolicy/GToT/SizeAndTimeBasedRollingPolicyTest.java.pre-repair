package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;
import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicyTest {

    /**
     * Helper method to create a fresh policy instance with a sane file name pattern.
     */
    private SizeAndTimeBasedRollingPolicy<Object> createPolicy() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        // a minimal but valid pattern – the actual pattern is not used by the tests
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.txt");
        return policy;
    }

    /**
     * Verify that {@code setMaxFileSize} stores the value correctly.
     */
    @Test
    public void testSetMaxFileSize() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();
        FileSize size = FileSize.valueOf("10MB");
        policy.setMaxFileSize(size);

        // Use reflection to read the private field (the class does not expose a getter)
        java.lang.reflect.Field f = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        f.setAccessible(true);
        FileSize stored = (FileSize) f.get(policy);
        assertEquals("maxFileSize should be stored unchanged", size, stored);
    }

    /**
     * When {@code maxFileSize} is not set, {@code start()} must abort and the
     * policy must not be marked as started.
     */
    @Test
    public void testStartWithoutMaxFileSize() {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();
        policy.start();
        assertFalse("Policy should NOT be started when maxFileSize is null", policy.isStarted());
    }

    /**
     * Normal start – a valid {@code maxFileSize} and an un‑bounded total size cap.
     * The policy should become started.
     */
    @Test
    public void testStartWithValidMaxFileSize_UnboundedTotalSizeCap() {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();
        policy.setMaxFileSize(FileSize.valueOf("5MB")); // any positive size
        // do NOT set totalSizeCap → the parent treats it as un‑bounded
        policy.start();
        assertTrue("Policy should be started with valid maxFileSize and unbounded totalSizeCap",
                policy.isStarted());
    }

    /**
     * Edge case – {@code maxFileSize} set to zero. This is allowed by the
     * implementation (no explicit guard), therefore the policy should start.
     */
    @Test
    public void testStartWithZeroMaxFileSize() {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();
        policy.setMaxFileSize(new FileSize(0L));
        policy.start();
        assertTrue("Policy should start even when maxFileSize is zero", policy.isStarted());
    }

    /**
     * When {@code totalSizeCap} is smaller than {@code maxFileSize} the policy
     * must abort start-up.
     */
    @Test
    public void testStartWithTotalSizeCapSmallerThanMaxFileSize() {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();
        policy.setMaxFileSize(FileSize.valueOf("10MB"));
        policy.setTotalSizeCap(FileSize.valueOf("5MB")); // smaller than maxFileSize
        policy.start();
        assertFalse("Policy must NOT be started when totalSizeCap < maxFileSize",
                policy.isStarted());
    }

    /**
     * When {@code totalSizeCap} is larger than {@code maxFileSize} the policy
     * should start normally.
     */
    @Test
    public void testStartWithTotalSizeCapLargerThanMaxFileSize() {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();
        policy.setMaxFileSize(FileSize.valueOf("5MB"));
        policy.setTotalSizeCap(FileSize.valueOf("20MB")); // larger than maxFileSize
        policy.start();
        assertTrue("Policy should start when totalSizeCap > maxFileSize", policy.isStarted());
    }

    /**
     * Verify the {@code toString()} implementation follows the documented format.
     */
    @Test
    public void testToStringFormat() {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();
        String s = policy.toString();
        assertTrue("toString should start with the fully‑qualified class name",
                s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // The part after '@' must be the hash code of the instance
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertEquals("Hash part of toString must equal System.identityHashCode()",
                Integer.toHexString(System.identityHashCode(policy)), hashPart);
    }
}
