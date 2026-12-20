/*****************************************************************************************
 * Comprehensive JUnit‑4 test suite for {@link ch.qos.logback.core.hook.DefaultShutdownHook}
 *
 * The test class follows the step‑by‑step guidelines:
 *   1. List public methods (see the comment block below).
 *   2. Provide a basic test for each method.
 *   3. Identify edge‑cases / exceptional situations.
 *   4. Add dedicated tests for those cases.
 *   5. Merge everything into a single, self‑contained test file.
 *
 * No mocking frameworks are used – only real objects constructed from the public API
 * that is supplied in the problem statement.  Where we need to observe side‑effects
 * (e.g. the call to {@code addInfo}) we provide tiny stub implementations of the
 * required Logback interfaces.
 *
 * -------------------------------------------------------------------------------
 * Public methods of {@code DefaultShutdownHook}
 * -------------------------------------------------------------------------------
 *   • {@code public Duration getDelay()}
 *   • {@code public void setDelay(Duration delay)}
 *   • {@code public void run()}
 *
 * -------------------------------------------------------------------------------
 * Author:  simulated “three expert” consensus
 * Date:    2026‑12‑13
 *****************************************************************************************/

package ch.qos.logback.core.hook;

import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.Context;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class DefaultShutdownHookTest {

    /* -------------------------------------------------------------------------
     * Helper stub implementations
     * -------------------------------------------------------------------------
     * We need a concrete {@link Context} and {@link StatusManager} only to be able
     * to call the inherited {@code addInfo(..)} method without throwing a
     * {@code NullPointerException}.  The real Logback implementations are far
     * more complex, but for the purpose of these unit tests a minimal stub is
     * sufficient.
     * ---------------------------------------------------------------------- */

    /** Minimal {@link Context} implementation – all methods are no‑ops. */
    private static class StubContext implements Context {
        @Override public String getName() { return "stub"; }
        @Override public void setName(String name) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public void addStatus(Status status) {}
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void reset() {}
        @Override public void setStatusManager(StatusManager sm) {}
        @Override public StatusManager getStatusManager() { return null; }
    }

    /** Minimal {@link StatusManager} implementation – stores the last info message. */
    private static class StubStatusManager implements StatusManager {
        private String lastInfo;

        @Override public void add(Status status) {}
        @Override public void addInfo(String msg) { this.lastInfo = msg; }
        @Override public void addInfo(String msg, Throwable ex) { this.lastInfo = msg; }
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public boolean add(Status status, int i, long l) { return false; }
        @Override public int getLevel() { return 0; }
        @Override public void setLevel(int level) {}
        @Override public void clear() {}
        @Override public java.util.List<Status> getCopyOfStatusList() { return java.util.Collections.emptyList(); }
        @Override public java.util.List<Status> getStatusList() { return java.util.Collections.emptyList(); }
        @Override public java.util.List<Status> getStatusList(int i) { return java.util.Collections.emptyList(); }
        @Override public void add(Status status, int i, long l, boolean b) {}
        @Override public boolean isEmpty() { return true; }
        @Override public void add(Status status, int i, long l, boolean b, boolean b2) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29, boolean b30) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29, boolean b30, boolean b31) {}
        @Override public void add(Status status, int i, long l, boolean b, boolean b2, boolean b3, boolean b4, boolean b5, boolean b6, boolean b7, boolean b8, boolean b9, boolean b10, boolean b11, boolean b12, boolean b13, boolean b14, boolean b15, boolean b16, boolean b17, boolean b18, boolean b19, boolean b20, boolean b21, boolean b22, boolean b23, boolean b24, boolean b25, boolean b26, boolean b27, boolean b28, boolean b29, boolean b30, boolean b31, boolean b32) {}
        @Override public boolean isErrorFree() { return true; }
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status, int i, long l) {}
        @Override public void add(Status status, int i, long l, boolean b) {}
        @Override public String toString() { return "StubStatusManager"; }
    }

    /** Helper to create a {@link DefaultShutdownHook} that uses the stub context. */
    private DefaultShutdownHook createHook() {
        DefaultShutdownHook hook = new DefaultShutdownHook();
        // Attach a stub context so that calls to addInfo(..) do not NPE.
        StubContext stubContext = new StubContext();
        hook.setContext(stubContext);
        // Attach a stub status manager – not strictly needed for the tests,
        // but it mirrors a realistic setup.
        stubContext.setStatusManager(new StubStatusManager());
        return hook;
    }

    // -------------------------------------------------------------------------
    // 1. BASIC TESTS – one per public method
    // -------------------------------------------------------------------------

    /** Test that the default delay equals {@code DEFAULT_DELAY} (0 ms). */
    @Test
    public void testGetDelay_default() {
        DefaultShutdownHook hook = createHook();
        assertThat(hook.getDelay(), is(DefaultShutdownHook.DEFAULT_DELAY));
        assertEquals(0L, hook.getDelay().getMilliseconds());
    }

    /** Test that {@code setDelay} correctly updates the stored delay. */
    @Test
    public void testSetDelay_changesValue() {
        DefaultShutdownHook hook = createHook();
        Duration fiveSeconds = Duration.buildBySeconds(5);
        hook.setDelay(fiveSeconds);
        assertThat(hook.getDelay(), is(fiveSeconds));
        assertEquals(5_000L, hook.getDelay().getMilliseconds());
    }

    /**
     * Basic sanity test for {@code run()} when delay == 0.
     * The method should return quickly (no sleeping) and still invoke
     * {@code super.stop()} (which we cannot observe directly, but the test
     * ensures no exception is thrown and execution time is minimal).
     */
    @Test
    public void testRun_withoutDelay() {
        DefaultShutdownHook hook = createHook(); // delay defaults to 0
        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;
        // Expect the run to finish well under 10 ms (no sleep)
        assertTrue("run() took unexpectedly long: " + elapsedMs + " ms", elapsedMs < 10);
    }

    /**
     * Verify that {@code run()} sleeps for the configured delay.
     * We use a very small delay (20 ms) to keep the test fast while still
     * being able to detect the sleeping behavior.
     */
    @Test
    public void testRun_withPositiveDelay() {
        DefaultShutdownHook hook = createHook();
        Duration delay = Duration.buildByMilliseconds(20);
        hook.setDelay(delay);

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        // The method should have slept for at least the requested delay.
        assertThat("run() did not sleep long enough", elapsedMs, greaterThanOrEqualTo(20L));
        // It should not be excessively longer (allow some tolerance for scheduler).
        assertThat("run() slept far longer than expected", elapsedMs, lessThan(100L));
    }

    // -------------------------------------------------------------------------
    // 2. EDGE‑CASE & EXCEPTION TESTS
    // -------------------------------------------------------------------------

    /**
     * Passing {@code null} to {@code setDelay} leaves the internal field null.
     * The subsequent call to {@code run()} will then throw a {@link NullPointerException}
     * when it tries to evaluate {@code delay.getMilliseconds()}.  This behaviour
     * is not guarded against in the production code, so the test asserts that the
     * exception is indeed thrown.
     */
    @Test(expected = NullPointerException.class)
    public void testRun_nullDelay_throwsNPE() {
        DefaultShutdownHook hook = createHook();
        hook.setDelay(null); // illegal but allowed by the API
        hook.run();          // should NPE
    }

    /**
     * Verify that a very large delay (e.g., 1 second) does not cause an
     * {@link IllegalArgumentException} from {@code Thread.sleep(long)}.
     * The test uses a 1 second delay but measures the elapsed time to confirm
     * that the method actually waited (within a reasonable tolerance).
     */
    @Test
    public void testRun_largeDelay_noException() {
        DefaultShutdownHook hook = createHook();
        Duration oneSecond = Duration.buildBySeconds(1);
        hook.setDelay(oneSecond);

        long start = System.nanoTime();
        hook.run();
        long elapsedMs = (System.nanoTime() - start) / 1_000_000L;

        assertThat(elapsedMs, greaterThanOrEqualTo(950L)); // allow small scheduler variance
        assertThat(elapsedMs, lessThan(1500L));
    }

    /**
     * Ensure that {@code setDelay} accepts a Duration built by any of the
     * factory methods (seconds, minutes, hours).  This is not a functional test
     * of the factories themselves – it merely confirms that the hook stores the
     * value unchanged.
     */
    @Test
    public void testSetDelay_variousFactories() {
        DefaultShutdownHook hook = createHook();

        Duration byMinutes = Duration.buildByMinutes(2); // 120 000 ms
        hook.setDelay(byMinutes);
        assertEquals(120_000L, hook.getDelay().getMilliseconds());

        Duration byHours = Duration.buildByHours(0.5); // 30 min = 1_800_000 ms
        hook.setDelay(byHours);
        assertEquals(1_800_000L, hook.getDelay().getMilliseconds());
    }

    // -------------------------------------------------------------------------
    // 3. VERIFICATION OF LOGGING (addInfo) – optional but useful
    // -------------------------------------------------------------------------

    /**
     * When a positive delay is configured, {@code run()} should log a message
     * via {@code addInfo("Sleeping for " + delay)} before sleeping.
     * We capture the last info message through the {@link StubStatusManager}
     * attached to the context.
     */
    @Test
    public void testRun_logsSleepingMessage() {
        // Prepare hook with a stub status manager that records the last info msg.
        DefaultShutdownHook hook = new DefaultShutdownHook();
        StubContext ctx = new StubContext();
        StubStatusManager sm = new StubStatusManager();
        ctx.setStatusManager(sm);
        hook.setContext(ctx);

        Duration delay = Duration.buildByMilliseconds(15);
        hook.setDelay(delay);

        hook.run(); // will log and sleep

        // The stub status manager stores the last info message (if any).
        // Since the stub implementation only records info via addInfo(String),
        // we can retrieve it directly (the field is package‑private for test access).
        assertThat("Expected a log entry about sleeping", sm.lastInfo, containsString("Sleeping for"));
        assertThat(sm.lastInfo, containsString(delay.toString()));
    }
}
