package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicyTest {

    /**
     * Helper to extract the private {@code maxFileSize} field from the policy
     * using reflection.
     */
    private FileSize getMaxFileSizeViaReflection(SizeAndTimeBasedRollingPolicy<?> policy) throws Exception {
        Field f = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        f.setAccessible(true);
        return (FileSize) f.get(policy);
    }

    @Test
    public void testSetMaxFileSize_assignsFieldCorrectly() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        FileSize size = FileSize.valueOf("256KB");
        policy.setMaxFileSize(size);

        FileSize internal = getMaxFileSizeViaReflection(policy);
        assertEquals("The internal maxFileSize should match the value set via setter",
                size, internal);
    }

    @Test
    public void testStart_withoutMaxFileSize_failsToStart() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        // a minimal file name pattern is required by the parent class
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");

        policy.start();

        assertFalse("Policy must not be started when maxFileSize is not set", policy.isStarted());
        assertNull("TimeBasedFileNamingAndTriggeringPolicy must remain null on error",
                policy.getTimeBasedFileNamingAndTriggeringPolicy());
    }

    @Test
    public void testStart_withValidMaxFileSize_andUnboundedTotalSizeCap_startsSuccessfully() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
        policy.setMaxFileSize(FileSize.valueOf("10KB"));
        // Do NOT set a totalSizeCap – this leaves the policy in the default
        // “unbounded” state (isUnboundedTotalSizeCap() should return true).

        policy.start();

        assertTrue("Policy should be started when configuration is valid", policy.isStarted());

        TimeBasedFileNamingAndTriggeringPolicy<Object> triggeringPolicy =
                policy.getTimeBasedFileNamingAndTriggeringPolicy();

        assertNotNull("Triggering policy must be instantiated", triggeringPolicy);
        assertTrue("Triggering policy must be an instance of SizeAndTimeBasedFNATP",
                triggeringPolicy instanceof SizeAndTimeBasedFNATP);
    }

    @Test
    public void testStart_whenTotalSizeCapSmallerThanMaxFileSize_failsToStart() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        policy.setFileNamePattern("log-%d{yyyy-MM-dd}.%i.log");
        policy.setMaxFileSize(FileSize.valueOf("10KB"));
        // Set a totalSizeCap that is smaller than maxFileSize to trigger the error path
        policy.setTotalSizeCap(FileSize.valueOf("5KB"));

        policy.start();

        assertFalse("Policy must not be started when totalSizeCap < maxFileSize", policy.isStarted());
        assertNull("Triggering policy must remain null when start aborts",
                policy.getTimeBasedFileNamingAndTriggeringPolicy());
    }

    @Test
    public void testToString_containsClassNameAndHashCode() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        String s = policy.toString();

        assertTrue("toString should contain the simple class name",
                s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // Verify that the hash code part matches the actual hash code
        String expectedSuffix = String.valueOf(policy.hashCode());
        assertTrue("toString should end with the object's hash code",
                s.endsWith(expectedSuffix));
    }
}
