package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.ContextBase;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SizeAndTimeBasedRollingPolicy}.
 *
 * The tests cover:
 * <ul>
 *   <li>Behaviour of {@code start()} when mandatory {@code maxFileSize} is missing.</li>
 *   <li>Behaviour of {@code start()} when {@code totalSizeCap} is smaller than {@code maxFileSize}.</li>
 *   <li>Successful start – the embedded {@link SizeAndTimeBasedFNATP} is created,
 *       receives the configured {@code maxFileSize} and the policy reports as started.</li>
 *   <li>Setter {@code setMaxFileSize(FileSize)} correctly stores the value.</li>
 *   <li>Correct format of {@code toString()}.</li>
 * </ul>
 *
 * Only public API and concrete classes that appear in the supplied source are used.
 * No mocking frameworks are employed; a real {@link ContextBase} instance supplies the
 * required {@link ch.qos.logback.core.Context}.
 */
public class SizeAndTimeBasedRollingPolicyTest {

    /** Helper to create a fresh policy with a ready context. */
    private SizeAndTimeBasedRollingPolicy<Object> createPolicy() {
        SizeAndTimeBasedRollingPolicy<Object> policy = new SizeAndTimeBasedRollingPolicy<>();
        Context ctx = new ContextBase();               // concrete Context implementation from Logback
        policy.setContext(ctx);
        return policy;
    }

    /** Extract the private {@code maxFileSize} field from {@link SizeAndTimeBasedFNATP}. */
    private FileSize getMaxFileSizeFromFNATP(TimeBasedFileNamingAndTriggeringPolicy<Object> tp) throws Exception {
        // The concrete type is SizeAndTimeBasedFNATP – we can safely cast.
        Class<?> fnatpClass = tp.getClass();
        Field maxFileSizeField = fnatpClass.getDeclaredField("maxFileSize");
        maxFileSizeField.setAccessible(true);
        return (FileSize) maxFileSizeField.get(tp);
    }

    @Test
    public void startFailsWhenMaxFileSizeIsMissing() {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();

        // No maxFileSize set – start must abort and the policy must not be marked as started.
        policy.start();

        assertFalse("Policy should not be started when maxFileSize is null", policy.isStarted());
    }

    @Test
    public void startFailsWhenTotalSizeCapIsSmallerThanMaxFileSize() {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();

        // Configure a maxFileSize of 10 MB.
        FileSize max = FileSize.valueOf("10MB");
        policy.setMaxFileSize(max);

        // totalSizeCap of 5 MB is smaller → start must abort.
        policy.setTotalSizeCap(FileSize.valueOf("5MB"));

        policy.start();

        assertFalse("Policy should not be started when totalSizeCap < maxFileSize", policy.isStarted());
    }

    @Test
    public void startSucceedsWhenConfigurationIsValid() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();

        // Valid configuration: maxFileSize = 10 MB, totalSizeCap = 20 MB.
        FileSize max = FileSize.valueOf("10MB");
        policy.setMaxFileSize(max);
        policy.setTotalSizeCap(FileSize.valueOf("20MB"));

        policy.start();

        // The policy must report as started.
        assertTrue("Policy should be started with a valid configuration", policy.isStarted());

        // The triggering policy must be an instance of SizeAndTimeBasedFNATP.
        TimeBasedFileNamingAndTriggeringPolicy<Object> tp = policy.getTimeBasedFileNamingAndTriggeringPolicy();
        assertNotNull("Triggering policy must not be null after start()", tp);
        assertTrue("Triggering policy should be a SizeAndTimeBasedFNATP",
                tp instanceof SizeAndTimeBasedFNATP);

        // Verify that the embedded FNATP received the maxFileSize we set.
        FileSize maxFromFNATP = getMaxFileSizeFromFNATP(tp);
        assertEquals("Embedded FNATP must hold the configured maxFileSize", max, maxFromFNATP);
    }

    @Test
    public void setMaxFileSizeStoresValueCorrectly() throws Exception {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();

        FileSize size = FileSize.valueOf("512KB");
        policy.setMaxFileSize(size);

        // Use reflection to read the private field directly.
        Field field = SizeAndTimeBasedRollingPolicy.class.getDeclaredField("maxFileSize");
        field.setAccessible(true);
        FileSize stored = (FileSize) field.get(policy);

        assertEquals("setMaxFileSize should store the provided FileSize", size, stored);
    }

    @Test
    public void toStringReturnsClassNameAndHashCode() {
        SizeAndTimeBasedRollingPolicy<Object> policy = createPolicy();

        String s = policy.toString();

        // Expected pattern: "c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@<hash>"
        assertTrue("toString() should start with class name",
                s.startsWith("c.q.l.core.rolling.SizeAndTimeBasedRollingPolicy@"));
        // The part after '@' must be a decimal representation of the object's hash code.
        String hashPart = s.substring(s.indexOf('@') + 1);
        try {
            int hash = Integer.parseInt(hashPart);
            // The hash we parsed must equal the actual hash code.
            assertEquals("Hash code part of toString() must match object's hashCode()", policy.hashCode(), hash);
        } catch (NumberFormatException e) {
            fail("Hash part of toString() is not a valid integer: " + hashPart);
        }
    }
}
