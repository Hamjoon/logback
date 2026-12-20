package ch.qos.logback.core.rolling;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 *
 * The class under test is abstract, therefore a simple concrete subclass is
 * defined inside the test file to be able to instantiate it.
 *
 * The tests cover:
 * <ul>
 *   <li>Public method signatures extraction</li>
 *   <li>Basic start/stop lifecycle behaviour</li>
 *   <li>Edge‑case scenarios such as repeated start/stop calls</li>
 *   <li>State consistency after a sequence of lifecycle calls</li>
 * </ul>
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of {@link TriggeringPolicyBase}
     * required for instantiation. The generic type parameter is {@code Object}
     * because the abstract class does not use it in the methods we test.
     */
    private static class ConcreteTriggeringPolicy extends TriggeringPolicyBase<Object> {
        @Override
        public boolean isTriggeringEvent(java.io.File activeFile, Object event) {
            // Simple deterministic implementation – not used in the lifecycle tests.
            return false;
        }
    }

    /**
     * Extracted public method signatures of {@link TriggeringPolicyBase}.
     *
     * <pre>
     * public void start()
     * public void stop()
     * public boolean isStarted()
     * </pre>
     *
     * The test suite below validates the contract of each method.
     */

    @Test
    public void testDefaultNotStarted() {
        ConcreteTriggeringPolicy policy = new ConcreteTriggeringPolicy();
        assertFalse("Policy should not be started after construction", policy.isStarted());
    }

    @Test
    public void testStartSetsStartedTrue() {
        ConcreteTriggeringPolicy policy = new ConcreteTriggeringPolicy();
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());
    }

    @Test
    public void testStopSetsStartedFalse() {
        ConcreteTriggeringPolicy policy = new ConcreteTriggeringPolicy();
        policy.start(); // bring to started state first
        policy.stop();
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }

    @Test
    public void testRepeatedStartKeepsStartedTrue() {
        ConcreteTriggeringPolicy policy = new ConcreteTriggeringPolicy();
        policy.start();
        policy.start(); // second start – should be idempotent
        assertTrue("Repeated start() calls should keep the policy started", policy.isStarted());
    }

    @Test
    public void testRepeatedStopKeepsStartedFalse() {
        ConcreteTriggeringPolicy policy = new ConcreteTriggeringPolicy();
        policy.start();
        policy.stop();
        policy.stop(); // second stop – should be idempotent
        assertFalse("Repeated stop() calls should keep the policy stopped", policy.isStarted());
    }

    @Test
    public void testStartAfterStopTransitionsToStarted() {
        ConcreteTriggeringPolicy policy = new ConcreteTriggeringPolicy();
        policy.start();
        policy.stop();
        assertFalse("Policy should be stopped after stop()", policy.isStarted());

        policy.start(); // start again
        assertTrue("Policy should be started again after start()", policy.isStarted());
    }

    @Test
    public void testStopWithoutStartRemainsStopped() {
        ConcreteTriggeringPolicy policy = new ConcreteTriggeringPolicy();
        policy.stop(); // stop without a prior start
        assertFalse("Calling stop() before start() should leave policy not started", policy.isStarted());
    }

    @Test
    public void testLifecycleSequence() {
        ConcreteTriggeringPolicy policy = new ConcreteTriggeringPolicy();

        // 1. initial state
        assertFalse(policy.isStarted());

        // 2. start
        policy.start();
        assertTrue(policy.isStarted());

        // 3. start again (idempotent)
        policy.start();
        assertTrue(policy.isStarted());

        // 4. stop
        policy.stop();
        assertFalse(policy.isStarted());

        // 5. stop again (idempotent)
        policy.stop();
        assertFalse(policy.isStarted());

        // 6. start again
        policy.start();
        assertTrue(policy.isStarted());
    }
}
