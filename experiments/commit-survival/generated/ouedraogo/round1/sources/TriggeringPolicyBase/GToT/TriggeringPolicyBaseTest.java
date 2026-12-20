package ch.qos.logback.core.rolling;
import ch.qos.logback.core.spi.LifeCycle;


import org.junit.Test;
import static org.junit.Assert.*;
import java.io.File;

/**
 * Unit tests for {@link TriggeringPolicyBase}.
 *
 * <p>This test class covers:
 * <ul>
 *   <li>Extraction of all public methods and their signatures.</li>
 *   <li>Basic functionality tests for {@code start()}, {@code stop()} and {@code isStarted()}.</li>
 *   <li>Edge‑case scenarios such as repeated starts/stops and state checks before any lifecycle call.</li>
 *   <li>Verification that the class correctly implements {@link LifeCycle}.</li>
 * </ul>
 *
 * <p>Because {@link TriggeringPolicyBase} is abstract, a minimal concrete subclass
 * {@code DummyTriggeringPolicy} is defined inside the test suite.  The subclass provides
 * a trivial implementation of {@link TriggeringPolicy#isTriggeringEvent(File, Object)} so
 * that instances of the abstract class can be created without using any mocking framework.
 */
public class TriggeringPolicyBaseTest {

    /**
     * Minimal concrete implementation of {@link TriggeringPolicyBase}.
     * It supplies a dummy {@code isTriggeringEvent} implementation required by the
     * {@link TriggeringPolicy} interface but does not affect the lifecycle tests.
     */
    private static class DummyTriggeringPolicy extends TriggeringPolicyBase<String>
            implements TriggeringPolicy<String> {

        @Override
        public boolean isTriggeringEvent(File activeFile, String event) {
            // Simple deterministic behaviour – not used in lifecycle tests.
            return false;
        }
    }

    // -------------------------------------------------------------------------
    // 1. List of public methods (including inherited ones) with signatures
    // -------------------------------------------------------------------------
    //
    //   public void start()
    //   public void stop()
    //   public boolean isStarted()
    //
    //   (Inherited from LifeCycle)
    //   public void setContext(Context context)
    //   public Context getContext()
    //   public void addStatus(Status status)
    //   public void addInfo(String msg)
    //   public void addInfo(String msg, Throwable ex)
    //   public void addWarn(String msg)
    //   public void addWarn(String msg, Throwable ex)
    //   public void addError(String msg)
    //   public void addError(String msg, Throwable ex)
    // -------------------------------------------------------------------------

    /**
     * Verify that a newly created instance reports {@code false} for {@code isStarted()}
     * before any lifecycle method is invoked.
     */
    @Test
    public void testInitialState_isStartedFalse() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        assertFalse("Policy should not be started initially", policy.isStarted());
    }

    /**
     * Basic test that {@code start()} puts the policy into the started state.
     */
    @Test
    public void testStart_setsIsStartedTrue() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        assertTrue("Policy should be started after start()", policy.isStarted());
    }

    /**
     * Basic test that {@code stop()} puts the policy into the stopped state.
     */
    @Test
    public void testStop_setsIsStartedFalse() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();               // first start
        policy.stop();                // then stop
        assertFalse("Policy should not be started after stop()", policy.isStarted());
    }

    /**
     * Edge case: calling {@code stop()} before any {@code start()} should leave the
     * policy in the stopped state without throwing an exception.
     */
    @Test
    public void testStopBeforeStart_isIdempotent() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        // No start performed
        policy.stop();                // should be safe
        assertFalse("Policy should remain not started after stop() without prior start()", policy.isStarted());
    }

    /**
     * Edge case: invoking {@code start()} multiple times should keep the policy in the
     * started state and must not throw any exception.
     */
    @Test
    public void testRepeatedStart_isIdempotent() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        policy.start();               // second call – should be harmless
        assertTrue("Policy should stay started after repeated start()", policy.isStarted());
    }

    /**
     * Edge case: invoking {@code stop()} multiple times should keep the policy in the
     * stopped state and must not throw any exception.
     */
    @Test
    public void testRepeatedStop_isIdempotent() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();
        policy.start();
        policy.stop();
        policy.stop();                // second call – should be harmless
        assertFalse("Policy should stay stopped after repeated stop()", policy.isStarted());
    }

    /**
     * Transition test: start → stop → start should correctly toggle the state each time.
     */
    @Test
    public void testStartStopStart_cycle() {
        DummyTriggeringPolicy policy = new DummyTriggeringPolicy();

        policy.start();
        assertTrue("After first start()", policy.isStarted());

        policy.stop();
        assertFalse("After first stop()", policy.isStarted());

        policy.start();
        assertTrue("After second start()", policy.isStarted());
    }

    /**
     * Verify that the class truly implements {@link LifeCycle} by checking that the
     * methods declared in the interface are present and behave as expected.
     * This is a compile‑time guarantee, but the runtime test ensures no accidental
     * overriding has changed semantics.
     */
    @Test
    public void testImplementsLifeCycleContract() {
        LifeCycle lc = new DummyTriggeringPolicy(); // upcast to LifeCycle
        assertFalse(lc.isStarted());

        lc.start();
        assertTrue(lc.isStarted());

        lc.stop();
        assertFalse(lc.isStarted());
    }
}
