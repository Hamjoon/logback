package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link SizeAndTimeBasedFNATP}.
 *
 * <p>The class under test only overrides {@code start()} to emit a warning
 * and then delegate to the superclass implementation.  The tests therefore
 * concentrate on:</p>
 *
 * <ul>
 *   <li>Verification that the expected warning message is emitted.</li>
 *   <li>Verification that the policy becomes {@code started} after the call.</li>
 *   <li>Idempotence of {@code start()} – calling it more than once does not
 *       corrupt the internal state.</li>
 *   <li>Robustness when no {@link Context} is supplied (the default
 *       {@code ContextAwareBase} behaviour should not throw).</li>
 * </ul>
 *
 * <p>To capture the warning without relying on the internal {@code StatusManager}
 * we create a small test‑specific subclass that overrides {@code addWarn(String)}
 * and stores the message in a field.  This approach respects the instruction
 * not to mock or subclass abstract library types – we are subclassing the concrete
 * class under test only for observation purposes.</p>
 */
public class SizeAndTimeBasedFNATPTest {

    /**
     * Test‑specific subclass that records the last warning message passed to
     * {@code addWarn(String)}.
     */
    private static class TestableSizeAndTimeBasedFNATP<E> extends SizeAndTimeBasedFNATP<E> {
        private String lastWarnMessage = null;

        @Override
        public void addWarn(String msg) {
            // Capture the warning instead of delegating to the real ContextAwareBase implementation.
            this.lastWarnMessage = msg;
        }

        public String getLastWarnMessage() {
            return lastWarnMessage;
        }
    }

    /**
     * Typical use case: invoking {@code start()} should emit the deprecation
     * warning and mark the policy as started.
     */
    @Test
    public void testStartAddsWarningAndMarksStarted() {
        TestableSizeAndTimeBasedFNATP<Object> policy = new TestableSizeAndTimeBasedFNATP<>();

        // Pre‑condition: not started and no warning recorded.
        assertFalse("Policy should not be started before start()", policy.isStarted());
        assertNull("No warning should have been recorded yet", policy.getLastWarnMessage());

        policy.start();

        // Verify that the exact warning message defined in the source is recorded.
        String expectedWarning = "SizeAndTimeBasedFNATP class was renamed as SizeAndTimeBasedFileNamingAndTriggeringPolicy.";
        assertEquals("Warning message must match the one emitted by start()", expectedWarning,
                policy.getLastWarnMessage());

        // After start the policy must report itself as started.
        assertTrue("Policy must be started after invoking start()", policy.isStarted());
    }

    /**
     * Edge case: calling {@code start()} a second time must not change the
     * warning message and must leave the policy in a consistent started state.
     */
    @Test
    public void testStartIsIdempotent() {
        TestableSizeAndTimeBasedFNATP<Object> policy = new TestableSizeAndTimeBasedFNATP<>();

        policy.start(); // first invocation
        String firstWarning = policy.getLastWarnMessage();

        // Second invocation – should not throw and should keep the same warning.
        policy.start();
        String secondWarning = policy.getLastWarnMessage();

        assertEquals("Warning message should remain unchanged on subsequent start() calls",
                firstWarning, secondWarning);
        assertTrue("Policy must still be started after a second start()", policy.isStarted());
    }

    /**
     * Error‑scenario‑like test: start the policy without providing a {@link Context}.
     * The overridden {@code addWarn} does not depend on any context, therefore
     * no exception should be thrown and the policy should still become started.
     */
    @Test
    public void testStartWithoutExplicitContextDoesNotThrow() {
        TestableSizeAndTimeBasedFNATP<Object> policy = new TestableSizeAndTimeBasedFNATP<>();

        // No context is set – this mimics a configuration where the framework
        // does not inject a Context.  The implementation must tolerate this.
        try {
            policy.start();
        } catch (Exception e) {
            fail("Calling start() without a Context should not throw, but got: " + e);
        }

        assertTrue("Policy must be started even when no Context is supplied", policy.isStarted());
        assertNotNull("A warning should still be recorded even without a Context",
                policy.getLastWarnMessage());
    }

    /**
     * Verify that the warning message contains the fully‑qualified class name
     * of the replacement policy – this guards against accidental changes to the
     * wording in future versions.
     */
    @Test
    public void testWarningMessageContainsReplacementClassName() {
        TestableSizeAndTimeBasedFNATP<Object> policy = new TestableSizeAndTimeBasedFNATP<>();
        policy.start();

        String warning = policy.getLastWarnMessage();
        assertNotNull("Warning message must not be null", warning);
        assertThat("Warning should mention the replacement class name",
                warning, org.hamcrest.Matchers.containsString(
                        SizeAndTimeBasedFileNamingAndTriggeringPolicy.class.getSimpleName()));
    }
}
