package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.rolling.SizeAndTimeBasedRollingPolicy;
import ch.qos.logback.core.rolling.SizeAndTimeBasedFileNamingAndTriggeringPolicy;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class SizeAndTimeBasedRollingPolicyTest {

    /**
     * Helper that extracts the {@code maxFileSize} field from a
     * {@link SizeAndTimeBasedFileNamingAndTriggeringPolicy} instance via reflection.
     */
    private FileSize getInternalMaxFileSize(Object policy) throws Exception {
        Field f = policy.getClass().getDeclaredField("maxFileSize");
        f.setAccessible(true);
        return (FileSize) f.get(policy);
    }

    @Test
    public void startWithoutMaxFileSizeShouldNotStart() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        // do NOT set maxFileSize
        policy.start();

        // because maxFileSize is mandatory the policy must stay stopped
        assertFalse("Policy should not be started when maxFileSize is missing", policy.isStarted());
    }

    @Test
    public void setMaxFileSizeWorks() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        FileSize size = FileSize.valueOf("10MB");
        policy.setMaxFileSize(size);

        // use reflection to verify the field was set correctly
        try {
            Field f = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
            f.setAccessible(true);
            FileSize stored = (FileSize) f.get(policy);
            assertEquals("Stored maxFileSize must be the one we set", size, stored);
        } catch (Exception e) {
            fail("Reflection failed: " + e);
        }
    }

    @Test
    public void startWithValidMaxFileSizeInitialisesInternalPolicy() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        FileSize maxSize = FileSize.valueOf("5MB");
        policy.setMaxFileSize(maxSize);
        policy.start();

        // The policy should be started
        assertTrue("Policy should be started when maxFileSize is supplied", policy.isStarted());

        // The internal TimeBasedFileNamingAndTriggeringPolicy must be an instance of
        // SizeAndTimeBasedFileNamingAndTriggeringPolicy
        TimeBasedFileNamingAndTriggeringPolicy<Object> internal = policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull("Internal policy must not be null after start()", internal);
        assertTrue("Internal policy must be a SizeAndTimeBasedFileNamingAndTriggeringPolicy",
                internal instanceof SizeAndTimeBasedFileNamingAndTriggeringPolicy);

        // Verify that the internal policy received the same maxFileSize
        FileSize internalMax = getInternalMaxFileSize(internal);
        assertEquals("Internal maxFileSize must match the one set on the rolling policy", maxSize, internalMax);
    }

    @Test
    public void startFailsWhenTotalSizeCapIsSmallerThanMaxFileSize() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();

        // maxFileSize larger than totalSizeCap
        policy.setMaxFileSize(FileSize.valueOf("20MB"));
        policy.setTotalSizeCap(FileSize.valueOf("5MB")); // smaller than maxFileSize

        policy.start();

        // start should abort and the policy must remain stopped
        assertFalse("Policy should not start when totalSizeCap < maxFileSize", policy.isStarted());
    }

    @Test
    public void toStringContainsClassNameAndHashCode() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        String s = policy.toString();

        assertTrue("toString should contain the simple class name",
                s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // the part after '@' must be the hash code of the instance
        String hashPart = s.substring(s.indexOf('@') + 1);
        assertEquals("Hash code part must match the object's hashCode()",
                Integer.toHexString(System.identityHashCode(policy)), hashPart);
    }
}
