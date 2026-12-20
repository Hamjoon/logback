package ch.qos.logback.core.rolling;

import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.util.Duration;
import ch.qos.logback.core.util.FileSize;
import ch.qos.logback.core.status.Status;
import ch.qos.logback.core.status.StatusManager;
import ch.qos.logback.core.Context;
import org.junit.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import static org.junit.Assert.*;

/**
 * JUnit‑4 test suite for {@link SizeAndTimeBasedFNATP}.
 *
 * <p>The suite follows the steps requested:
 * <ol>
 *   <li>List all public methods of {@code SizeAndTimeBasedFNATP} (only {@code start()} is declared
 *       in the class itself; the rest are inherited from the super‑classes).</li>
 *   <li>Provide a basic test for each public method.</li>
 *   <li>Identify edge‑case / exception scenarios.</li>
 *   <li>Write dedicated tests for those scenarios.</li>
 *   <li>Combine everything into a single test file.</li>
 * </ol>
 *
 * <p>Because the library classes are not mocked (as required), a tiny in‑memory implementation of
 * {@link Context} and {@link StatusManager} is supplied so that we can inspect the warning that
 * {@code SizeAndTimeBasedFNATP.start()} adds via {@code ContextAwareBase.addWarn(...)}.
 *
 * @author  OpenAI ChatGPT
 */
public class SizeAndTimeBasedFNATPTest {

    /* -------------------------------------------------------------
     *  Helper classes – lightweight Context and StatusManager
     * ------------------------------------------------------------- */

    /**
     * Minimal {@link StatusManager} that records added {@link Status} objects.
     */
    private static class TestStatusManager implements StatusManager {

        private final List<Status> statusList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        // The remaining methods of the interface are not needed for the tests.
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void add(Status status, int i) {}
        @Override public boolean contains(Status status) { return false; }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public void addAll(List<Status> statusList) {}
        @Override public void reset() { statusList.clear(); }
    }

    /**
     * Minimal {@link Context} implementation that supplies the {@link TestStatusManager}.
     */
    private static class TestContext implements Context {

        private final TestStatusManager statusManager = new TestStatusManager();

        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public void putObject(String key, Object value) {}
        @Override public Object getObject(String key) { return null; }
        @Override public void addInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void removeInstanceListener(ch.qos.logback.core.spi.LifeCycle listener) {}
        @Override public void addTurboFilter(ch.qos.logback.classic.turbo.TurboFilter tf) {}
        @Override public void reset() {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return true; }
        @Override public StatusManager getStatusManager() { return statusManager; }
        @Override public void addStatus(Status status) { statusManager.add(status); }
        @Override public void addInfo(String msg) {}
        @Override public void addInfo(String msg, Throwable ex) {}
        @Override public void addWarn(String msg) {}
        @Override public void addWarn(String msg, Throwable ex) {}
        @Override public void addError(String msg) {}
        @Override public void addError(String msg, Throwable ex) {}
        @Override public void addError(Status status) {}
        @Override public void addInfo(Status status) {}
        @Override public void addWarn(Status status) {}
        @Override public void addInfo(Status status, int i) {}
        @Override public void addWarn(Status status, int i) {}
        @Override public void addError(Status status, int i) {}
        @Override public void add(Status status, int i) {}
        @Override public void add(Status status) {}
        @Override public void addInfo(String msg, Object... args) {}
        @Override public void addWarn(String msg, Object... args) {}
        @Override public void addError(String msg, Object... args) {}
        @Override public void log(ch.qos.logback.core.spi.ContextAware origin, ch.qos.logback.core.status.Status status) {}
        @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
        @Override public boolean isPackagingDataEnabled() { return false; }
    }

    /* -------------------------------------------------------------
     *  1.  Public methods declared in SizeAndTimeBasedFNATP
     * ------------------------------------------------------------- */

    // The class itself declares only one public method:
    //   public void start()
    // All other public methods are inherited from the super‑classes
    // (e.g. isStarted(), stop(), setCheckIncrement(...), getCheckIncrement(),
    //  setCurrentTime(...), getCurrentTime(), etc.).

    /* -------------------------------------------------------------
     *  2.  Basic tests for each public method
     * ------------------------------------------------------------- */

    @Test
    public void testStartAddsWarningAndMarksStarted() {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>();
        TestContext testContext = new TestContext();
        fnap.setContext(testContext);

        // before start – not started and no warnings
        assertFalse("Policy should not be started before start()", fnap.isStarted());
        assertTrue("No warnings should be present before start()", testContext.getStatusManager().getCopyOfStatusList().isEmpty());

        // invoke start()
        fnap.start();

        // after start – policy must be started
        assertTrue("Policy must be started after start()", fnap.isStarted());

        // a warning containing the expected text must have been added
        List<Status> statuses = testContext.getStatusManager().getCopyOfStatusList();
        assertEquals("Exactly one status should have been recorded", 1, statuses.size());
        String warningMessage = statuses.get(0).getMessage();
        assertTrue("Warning must mention the class rename",
                warningMessage.contains("SizeAndTimeBasedFNATP class was renamed"));
    }

    @Test
    public void testStartIsIdempotentAndAddsWarningEachCall() {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>();
        TestContext testContext = new TestContext();
        fnap.setContext(testContext);

        // first call
        fnap.start();
        // second call
        fnap.start();

        // Two warnings must be recorded (the implementation does not guard against repeated calls)
        List<Status> statuses = testContext.getStatusManager().getCopyOfStatusList();
        assertEquals("Two warnings expected after calling start() twice", 2, statuses.size());
        for (Status s : statuses) {
            assertTrue("Each warning must contain the rename message",
                    s.getMessage().contains("SizeAndTimeBasedFNATP class was renamed"));
        }

        // Policy must still be started
        assertTrue(fnap.isStarted());
    }

    @Test
    public void testStopResetsStartedFlag() {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>();
        TestContext testContext = new TestContext();
        fnap.setContext(testContext);
        fnap.start();

        // Ensure it is started
        assertTrue(fnap.isStarted());

        // Stop the policy
        fnap.stop();

        // After stop the lifecycle flag should be false
        assertFalse("Policy should not be started after stop()", fnap.isStarted());
    }

    @Test
    public void testSetAndGetCurrentTime() {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>();
        TestContext testContext = new TestContext();
        fnap.setContext(testContext);
        fnap.start();

        long now = System.currentTimeMillis();
        fnap.setCurrentTime(now);
        assertEquals("Current time getter must return the value set via setCurrentTime()", now, fnap.getCurrentTime());
    }

    @Test
    public void testSetAndGetCheckIncrement() {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>();
        TestContext testContext = new TestContext();
        fnap.setContext(testContext);
        fnap.start();

        Duration d = Duration.buildByMinutes(5);
        fnap.setCheckIncrement(d);
        assertEquals("Check increment getter must return the value set via setCheckIncrement()", d, fnap.getCheckIncrement());
    }

    /* -------------------------------------------------------------
     *  3.  Edge‑case / exception tests
     * ------------------------------------------------------------- */

    @Test(expected = NullPointerException.class)
    public void testSetCheckIncrementWithNullThrowsException() {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>();
        TestContext testContext = new TestContext();
        fnap.setContext(testContext);
        fnap.start();

        // Passing null should raise NPE (the super‑class does not guard against it)
        fnap.setCheckIncrement(null);
    }

    @Test(expected = NullPointerException.class)
    public void testSetMaxFileSizeWithNullThrowsException() {
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>();
        TestContext testContext = new TestContext();
        fnap.setContext(testContext);
        fnap.start();

        // The API expects a non‑null FileSize; null should cause NPE.
        fnap.setMaxFileSize(null);
    }

    @Test
    public void testIsTriggeringEventWithNullFileAndNullEvent() {
        // The default implementation in the super‑class should return false when there is no file.
        SizeAndTimeBasedFNATP<Object> fnap = new SizeAndTimeBasedFNATP<>();
        TestContext testContext = new TestContext();
        fnap.setContext(testContext);
        fnap.start();

        assertFalse("isTriggeringEvent should return false for null file", fnap.isTriggeringEvent(null, null));
    }
}
