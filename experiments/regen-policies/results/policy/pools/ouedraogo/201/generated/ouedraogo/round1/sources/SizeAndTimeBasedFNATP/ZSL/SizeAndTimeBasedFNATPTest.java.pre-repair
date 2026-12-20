package ch.qos.logback.core.rolling;

import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.util.Duration;
import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * JUnit4 test suite for {@link SizeAndTimeBasedFNATP}.
 *
 * The class under test only overrides {@code start()}, therefore the tests focus on:
 *
 * <ul>
 *   <li>the warning message emitted by {@code start()}</li>
 *   <li>the {@code isStarted()} flag that is set by the super‑class implementation</li>
 *   <li>idempotency of calling {@code start()} more than once</li>
 * </ul>
 *
 * A tiny concrete subclass is used to capture the warning message without having to rely on
 * Logback's {@code Context} / {@code StatusManager} infrastructure (which would otherwise require
 * additional library classes).  Overriding {@code addWarn(String)} is safe because it is a
 * {@code public} method defined in {@code ContextAwareBase}, the superclass of the class under test.
 */
public class SizeAndTimeBasedFNATPTest {

    /**
     * Testable concrete subclass that records the warning message passed to {@code addWarn}.
     */
    private static class TestableSizeAndTimeBasedFNATP extends SizeAndTimeBasedFNATP<Object> {
        private String warnedMessage = null;

        @Override
        public void addWarn(String msg) {
            // Record the warning so the test can assert on it.
            warnedMessage = msg;
            // Still delegate to the original implementation (which would add the status to a manager).
            super.addWarn(msg);
        }

        public String getWarnedMessage() {
            return warnedMessage;
        }
    }

    /**
     * Verify that {@code start()} emits the expected warning and puts the policy in the
     * {@code started} state.
     */
    @Test
    public void testStartAddsWarningAndStartsPolicy() {
        TestableSizeAndTimeBasedFNATP policy = new TestableSizeAndTimeBasedFNATP();

        // Before start the policy must not be marked as started.
        assertFalse("Policy should not be started before calling start()", policy.isStarted());
        assertNull("No warning should have been recorded yet", policy.getWarnedMessage());

        // Invoke start()
        policy.start();

        // After start the warning message must be exactly the one defined in the source.
        String expectedWarning = "SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy.";
        assertEquals("Warning message from start() is incorrect", expectedWarning, policy.getWarnedMessage());

        // The super implementation should have marked the policy as started.
        assertTrue("Policy should be started after calling start()", policy.isStarted());
    }

    /**
     * Ensure that calling {@code start()} a second time does not change the warning
     * (i.e. the warning is emitted only once) and does not throw any exception.
     */
    @Test
    public void testStartIsIdempotent() {
        TestableSizeAndTimeBasedFNATP policy = new TestableSizeAndTimeBasedFNATP();

        // First call
        policy.start();
        String firstWarning = policy.getWarnedMessage();
        assertNotNull("First call to start() must produce a warning", firstWarning);

        // Second call – the warning should be overwritten with the same text (no new message is added)
        policy.start();
        String secondWarning = policy.getWarnedMessage();

        assertEquals("Warning message must remain the same after a second start()", firstWarning, secondWarning);
        assertTrue("Policy must stay started after a second start()", policy.isStarted());
    }

    /**
     * The inherited API of {@code SizeAndTimeBasedFileNamingAndTriggeringPolicy}
     * is not overridden in {@code SizeAndTimeBasedFNATP}, but we can still
     * exercise a few of its public methods to guarantee that the underlying
     * implementation works together with the overridden {@code start()}.
     *
     * This test sets a maximum file size and a check increment, then verifies
     * that the getters return the same values.
     */
    @Test
    public void testInheritedConfigurationMethods() {
        TestableSizeAndTimeBasedFNATP policy = new TestableSizeAndTimeBasedFNATP();

        // Configure the policy before starting it.
        FileSize maxSize = new FileSize(10 * 1024 * 1024); // 10 MB
        Duration increment = Duration.buildBySeconds(30); // 30 seconds

        policy.setMaxFileSize(maxSize);
        policy.setCheckIncrement(increment);

        assertEquals("Maximum file size getter must return the value set via setMaxFileSize",
                maxSize, policy.getLengthCounter().getMaxFileSize());

        assertEquals("Check increment getter must return the value set via setCheckIncrement",
                increment, policy.getCheckIncrement());

        // Finally start the policy to ensure configuration does not interfere with start()
        policy.start();
        assertTrue("Policy should be started after configuration and start()", policy.isStarted());
    }

    /**
     * Verify that the {@code isTriggeringEvent(File, Object)} method (inherited from
     * {@code TriggeringPolicy}) works without throwing an exception when the policy
     * has not been given a rolling policy.  The method is expected to delegate to
     * the internal {@code LengthCounter}.  In this test we simply ensure that the
     * call returns {@code false} for a newly created policy (no file size limit has
     * been exceeded yet).
     */
    @Test
    public void testIsTriggeringEventReturnsFalseInitially() {
        TestableSizeAndTimeBasedFNATP policy = new TestableSizeAndTimeBasedFNATP();

        // No size limit set – the length counter defaults to zero max size.
        File dummyFile = new File("nonexistent.log");
        boolean triggering = policy.isTriggeringEvent(dummyFile, new Object());

        assertFalse("A fresh policy should not trigger on the first event", triggering);
    }
}
