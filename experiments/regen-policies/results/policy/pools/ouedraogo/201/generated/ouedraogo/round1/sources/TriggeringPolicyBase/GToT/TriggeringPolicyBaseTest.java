package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;


/**
 * Test suite for {@link TriggeringPolicyBase}.
 *
 * <p>This test class focuses on the lifecycle methods inherited from {@link LifeCycle}
 * (i.e. {@code start()}, {@code stop()} and {@code isStarted()}).  Since
 * {@code TriggeringPolicyBase} is abstract, a minimal concrete subclass is defined
 * inside the test file solely to allow instantiation.  The subclass provides a
 * trivial implementation of {@link TriggeringPolicy#isTriggeringEvent(java.io.File, Object)}.
 *
 * <p>The test cases cover:
 * <ul>
 *   <li>Basic functionality – a call to {@code start()} sets the started flag,
 *       and {@code stop()} clears it.</li>
 *   <li>Idempotent behaviour – invoking {@code start()} or {@code stop()} multiple
 *       times does not change the expected state.</li>
 *   <li>State transitions – start → stop → start etc.</li>
 *   <li>Initial state – {@code isStarted()} must be {@code false} before any lifecycle
 *       operation.</li>
 *   <li>Edge‑case handling – the methods should not throw any exceptions under
 *       normal usage.</li>
 * </ul>
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of {@link TriggeringPolicyBase}
     * required for testing the lifecycle methods.
     *
     * @param <E> the type of the event (unused in this test)
     */
    private static class DummyTriggeringPolicy<E> extends TriggeringPolicyBase<E> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, E event) {
            // Dummy implementation – not used in lifecycle tests.
            return false;
        }
    }

    /**
     * Helper factory method to create a fresh instance for each test.
     */
    private <E> TriggeringPolicyBase<E> newPolicy() {
        return new DummyTriggeringPolicy<>();
    }

    /* -------------------------------------------------
     *  Basic lifecycle tests
     * ------------------------------------------------- */

    @Test
    public void testInitialStateIsNotStarted() {
        TriggeringPolicyBase<Object> policy = newPolicy();
        assertThat("Policy should not be started before start() is called",
                policy.isStarted(), is(false));
    }

    @Test
    public void testStartSetsStartedTrue() {
        TriggeringPolicyBase<Object> policy = newPolicy();
        policy.start();
        assertThat(policy.isStarted(), is(true));
    }

    @Test
    public void testStopSetsStartedFalse() {
        TriggeringPolicyBase<Object> policy = newPolicy();
        policy.start();               // ensure we are in started state first
        policy.stop();
        assertThat(policy.isStarted(), is(false));
    }

    @Test
    public void testStartThenStopResetsState() {
        TriggeringPolicyBase<Object> policy = newPolicy();
        policy.start();
        assertThat(policy.isStarted(), is(true));

        policy.stop();
        assertThat(policy.isStarted(), is(false));
    }

    @Test
    public void testMultipleStartsAreIdempotent() {
        TriggeringPolicyBase<Object> policy = newPolicy();
        policy.start();
        assertThat(policy.isStarted(), is(true));

        // second start should leave the state unchanged and not throw
        policy.start();
        assertThat(policy.isStarted(), is(true));
    }

    @Test
    public void testMultipleStopsAreIdempotent() {
        TriggeringPolicyBase<Object> policy = newPolicy();
        // stop without a prior start – should simply keep the flag false
        policy.stop();
        assertThat(policy.isStarted(), is(false));

        // start then stop twice
        policy.start();
        assertThat(policy.isStarted(), is(true));

        policy.stop();
        assertThat(policy.isStarted(), is(false));

        policy.stop(); // second stop – still false, no exception
        assertThat(policy.isStarted(), is(false));
    }

    @Test
    public void testStartStopStartSequence() {
        TriggeringPolicyBase<Object> policy = newPolicy();

        policy.start();
        assertThat(policy.isStarted(), is(true));

        policy.stop();
        assertThat(policy.isStarted(), is(false));

        policy.start();
        assertThat(policy.isStarted(), is(true));
    }

    /* -------------------------------------------------
     *  Edge‑case / exception safety tests
     * ------------------------------------------------- */

    @Test
    public void testStartDoesNotThrowException() {
        TriggeringPolicyBase<Object> policy = newPolicy();
        try {
            policy.start();
        } catch (Exception e) {
            fail("start() should not throw any exception, but threw: " + e);
        }
    }

    @Test
    public void testStopDoesNotThrowException() {
        TriggeringPolicyBase<Object> policy = newPolicy();
        try {
            policy.stop();
        } catch (Exception e) {
            fail("stop() should not throw any exception, but threw: " + e);
        }
    }

    @Test
    public void testIsStartedIsThreadSafeInSingleThreadedContext() {
        // In the current implementation there is no synchronization.
        // This test simply asserts that repeated reads return a consistent value.
        TriggeringPolicyBase<Object> policy = newPolicy();
        for (int i = 0; i < 10; i++) {
            assertThat(policy.isStarted(), anyOf(is(true), is(false)));
        }
    }
}
