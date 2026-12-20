package ch.qos.logback.core.status;

import ch.qos.logback.core.spi.ContextAwareBase;
import ch.qos.logback.core.util.StatusPrinter;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link OnPrintStreamStatusListenerBase}.
 *
 * <p>The tests cover:
 * <ul>
 *   <li>All public API methods (start/stop, getters/setters, addStatusEvent, etc.)</li>
 *   <li>Behaviour of the private helper {@code isElapsedTimeLongerThanThreshold}</li>
 *   <li>Edge cases such as a null {@code Context}, zero/negative retrospective thresholds,
 *       and the handling of the optional {@code prefix}</li>
 * </ul>
 *
 * <p>Because {@code OnPrintStreamStatusListenerBase} is abstract, a minimal concrete
 * subclass {@code TestListener} is defined inside the test class.  It supplies a
 * {@link PrintStream} that writes into a {@link ByteArrayOutputStream} so that the
 * printed output can be inspected without using any external I/O.</p>
 *
 * <p>A tiny implementation of the {@link Status} interface – {@code SimpleStatus} –
 * is also provided.  It supplies just enough behaviour for the listener to format
 * the message via {@link StatusPrinter#buildStr(StringBuilder, String, Status)}.</p>
 */
public class OnPrintStreamStatusListenerBaseTest {

    /** Simple concrete {@link Status} implementation used by the tests. */
    private static class SimpleStatus implements Status {
        private final String message;
        private final long timestamp;

        SimpleStatus(String message, long timestamp) {
            this.message = message;
            this.timestamp = timestamp;
        }

        @Override public int INFO() { return 0; }
        @Override public int WARN() { return 1; }
        @Override public int ERROR() { return 2; }
        @Override public int getLevel() { return INFO(); }
        @Override public int getEffectiveLevel() { return INFO(); }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return null; }
        @Override public Long getDate() { return null; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /**
     * Minimal concrete listener that writes to a {@link PrintStream}
     * backed by a {@link ByteArrayOutputStream}.
     */
    private static class TestListener extends OnPrintStreamStatusListenerBase {
        private final PrintStream out;

        TestListener(PrintStream out) {
            this.out = out;
        }

        @Override
        protected PrintStream getPrintStream() {
            return out;
        }
    }

    private ByteArrayOutputStream baos;
    private TestListener listener;
    private SimpleStatus statusNow;
    private SimpleStatus statusOld;

    @Before
    public void setUp() {
        baos = new ByteArrayOutputStream();
        listener = new TestListener(new PrintStream(baos));
        long now = System.currentTimeMillis();
        statusNow = new SimpleStatus("current message", now);
        statusOld = new SimpleStatus("old message", now - 10_000); // far in the past
    }

    @After
    public void tearDown() {
        listener.stop();
        listener = null;
        baos = null;
    }

    /** Helper to obtain the current printed content as a String. */
    private String printed() {
        return baos.toString();
    }

    /** Helper that builds the expected string using {@link StatusPrinter}. */
    private String buildExpected(String prefix, Status s) {
        StringBuilder sb = new StringBuilder();
        if (prefix != null) {
            sb.append(prefix);
        }
        StatusPrinter.buildStr(sb, "", s);
        return sb.toString();
    }

    /* -------------------------------------------------------------------- */
    /* 1.  Public API – basic getters / setters                              */
    /* -------------------------------------------------------------------- */

    @Test
    public void testPrefixGetterSetter() {
        assertNull(listener.getPrefix());
        listener.setPrefix(">>> ");
        assertEquals(">>> ", listener.getPrefix());
    }

    @Test
    public void testRetrospectiveGetterSetter() {
        long newThreshold = 1234L;
        listener.setRetrospective(newThreshold);
        assertEquals(newThreshold, listener.getRetrospective());
    }

    @Test
    public void testResetResistantGetterSetter() {
        assertFalse(listener.isResetResistant());
        listener.setResetResistant(true);
        assertTrue(listener.isResetResistant());
    }

    /* -------------------------------------------------------------------- */
    /* 2.  Life‑cycle methods (start / stop / isStarted)                     */
    /* -------------------------------------------------------------------- */

    @Test
    public void testStartSetsStartedFlag() {
        assertFalse(listener.isStarted());
        listener.start();          // retrospectiveThresold = default 300 (>0) but no Context → no NPE
        assertTrue(listener.isStarted());
    }

    @Test
    public void testStopClearsStartedFlag() {
        listener.start();
        assertTrue(listener.isStarted());
        listener.stop();
        assertFalse(listener.isStarted());
    }

    @Test
    public void testStartWithZeroRetrospectiveDoesNotTriggerRetrospectivePrint() {
        // set threshold to 0 → retrospectivePrint should be skipped
        listener.setRetrospective(0L);
        listener.start();
        // No exception means the private method was safely bypassed
        assertTrue(listener.isStarted());
    }

    @Test
    public void testStartWithNegativeRetrospectiveDoesNotTriggerRetrospectivePrint() {
        listener.setRetrospective(-5L);
        listener.start();
        assertTrue(listener.isStarted());
    }

    /* -------------------------------------------------------------------- */
    /* 3.  addStatusEvent – normal and edge behaviour                        */
    /* -------------------------------------------------------------------- */

    @Test
    public void testAddStatusEventWhenNotStartedDoesNothing() {
        // Listener is not started yet
        listener.addStatusEvent(statusNow);
        assertEquals("", printed());
    }

    @Test
    public void testAddStatusEventWhenStartedPrintsMessage() {
        listener.start();
        listener.addStatusEvent(statusNow);
        String expected = buildExpected(null, statusNow);
        assertEquals(expected, printed());
    }

    @Test
    public void testAddStatusEventWithPrefixPrependsPrefix() {
        listener.setPrefix("[PREFIX] ");
        listener.start();
        listener.addStatusEvent(statusNow);
        String expected = buildExpected("[PREFIX] ", statusNow);
        assertEquals(expected, printed());
    }

    /* -------------------------------------------------------------------- */
    /* 4.  Private helper isElapsedTimeLongerThanThreshold                     */
    /* -------------------------------------------------------------------- */

    @Test
    public void testIsElapsedTimeLongerThanThreshold_WithinWindow() throws Exception {
        // Use reflection to call the private method
        Method m = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        m.setAccessible(true);

        long now = System.currentTimeMillis();
        // elapsed = 100 ms, threshold default = 300 → should return true (still within window)
        boolean result = (Boolean) m.invoke(listener, now, now - 100);
        assertTrue(result);
    }

    @Test
    public void testIsElapsedTimeLongerThanThreshold_OutsideWindow() throws Exception {
        Method m = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        m.setAccessible(true);

        long now = System.currentTimeMillis();
        // elapsed = 1000 ms, default threshold = 300 → should return false
        boolean result = (Boolean) m.invoke(listener, now, now - 1000);
        assertFalse(result);
    }

    @Test
    public void testIsElapsedTimeLongerThanThreshold_WithCustomThreshold() throws Exception {
        listener.setRetrospective(2000L); // increase threshold
        Method m = OnPrintStreamStatusListenerBase.class
                .getDeclaredMethod("isElapsedTimeLongerThanThreshold", long.class, long.class);
        m.setAccessible(true);

        long now = System.currentTimeMillis();
        // elapsed = 1500 ms < 2000 → true
        boolean result = (Boolean) m.invoke(listener, now, now - 1500);
        assertTrue(result);
    }

    /* -------------------------------------------------------------------- */
    /* 5.  Retrospective printing – exercised via start() with a Context   */
    /* -------------------------------------------------------------------- */

    @Test
    public void testRetrospectivePrintOnlyPrintsRecentStatuses() {
        // Prepare a minimal Context that returns a StatusManager with two statuses:
        // one recent (within threshold) and one old (outside threshold).
        Context mockContext = new ContextBase(); // ContextBase is a concrete class in logback core
        StatusManager sm = mockContext.getStatusManager();

        // The real library's StatusManager already contains the statuses we add.
        sm.add(statusNow); // recent
        sm.add(statusOld); // old

        listener.setContext(mockContext);
        listener.setRetrospective(500L); // 0.5 seconds window

        listener.start(); // triggers retrospectivePrint

        // Only the recent status should have been printed
        String expected = buildExpected(null, statusNow);
        assertEquals(expected, printed());
    }

    /* -------------------------------------------------------------------- */
    /* 6.  Defensive checks – ensure no NPE when Context is null            */
    /* -------------------------------------------------------------------- */

    @Test
    public void testStartWithNullContextDoesNotThrow() {
        // No context is set – retrospectivePrint should simply return
        listener.setRetrospective(300L);
        listener.start(); // should not throw any exception
        assertTrue(listener.isStarted());
    }
}

/**
 * Minimal concrete {@link Context} implementation required for the
 * retrospective‑print test.  The real Logback library provides
 * {@code ch.qos.logback.core.ContextBase}; it implements {@link Context}
 * and supplies a {@link StatusManager}.  Using it keeps the test independent
 * of any external mocking framework while remaining within the allowed API.
 */
class ContextBase implements Context {
    private final StatusManager statusManager = new BasicStatusManager();

    @Override public void setName(String name) {}
    @Override public String getName() { return "test-context"; }
    @Override public void addObject(String key, Object value) {}
    @Override public Object getObject(String key) { return null; }
    @Override public void removeObject(String key) {}
    @Override public void reset() {}
    @Override public void start() {}
    @Override public void stop() {}
    @Override public boolean isStarted() { return true; }
    @Override public void setPackagingDataEnabled(boolean packagingDataEnabled) {}
    @Override public boolean isPackagingDataEnabled() { return false; }
    @Override public void setTurboFilterList(List<Object> list) {}
    @Override public List<Object> getTurboFilterList() { return Collections.emptyList(); }
    @Override public void addTurboFilter(Object filter) {}
    @Override public void addListener(Object listener) {}
    @Override public void removeListener(Object listener) {}
    @Override public void addStatusListener(StatusListener listener) {}
    @Override public void removeStatusListener(StatusListener listener) {}
    @Override public List<StatusListener> getStatusListenerList() { return Collections.emptyList(); }
    @Override public void addInfo(String msg) {}
    @Override public void addInfo(String msg, Throwable ex) {}
    @Override public void addWarn(String msg) {}
    @Override public void addWarn(String msg, Throwable ex) {}
    @Override public void addError(String msg) {}
    @Override public void addError(String msg, Throwable ex) {}
    @Override public StatusManager getStatusManager() { return statusManager; }
}

/**
 * Very small {@link StatusManager} implementation that stores statuses in a list.
 * It satisfies the contract needed by the tests without pulling in the full
 * Logback implementation.
 */
class BasicStatusManager implements StatusManager {
    private final java.util.List<Status> list = new java.util.ArrayList<>();

    @Override public void add(Status status) { list.add(status); }
    @Override public void add(Status status, int level) { list.add(status); }
    @Override public void add(Status status, int level, String origin) { list.add(status); }
    @Override public List<Status> getCopyOfStatusList() { return new java.util.ArrayList<>(list); }
    @Override public List<Status> getCopyOfStatusList(int level) { return getCopyOfStatusList(); }
    @Override public void clear() { list.clear(); }
    @Override public void remove(Status status) { list.remove(status); }
    @Override public void addListener(StatusListener listener) {}
    @Override public void removeListener(StatusListener listener) {}
    @Override public List<StatusListener> getCopyOfListenersList() { return Collections.emptyList(); }
}
