package ch.qos.logback.core.status;

import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.PropertyContainer;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.ConfigurationEvent;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusUtil}.
 *
 * <p>Only the public API that is visible in the supplied source code
 * (and the small set of dependency signatures) is used.
 * No external Logback implementation classes are referenced;
 * minimal concrete implementations of {@link Status},
 * {@link StatusManager} and {@link Context} are provided as inner
 * test helpers.</p>
 */
public class StatusUtilTest {

    /* --------------------------------------------------------------------- */
    /*  Helper concrete implementations                                      */
    /* --------------------------------------------------------------------- */

    /** Simple {@link Status} implementation used in the tests. */
    static class TestStatus implements Status {
        private final int level;
        private final long timestamp;
        private final String message;
        private final Throwable throwable;
        private final Object origin;

        TestStatus(int level, long timestamp, String message) {
            this(level, timestamp, message, null, null);
        }

        TestStatus(int level, long timestamp, String message, Throwable throwable) {
            this(level, timestamp, message, throwable, null);
        }

        TestStatus(int level, long timestamp, String message, Throwable throwable, Object origin) {
            this.level = level;
            this.timestamp = timestamp;
            this.message = message;
            this.throwable = throwable;
            this.origin = origin;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public long getTimestamp() { return timestamp; }

        /* The remaining methods are not needed for the tests – provide trivial defaults */
        @Override public Long getDate() { return null; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) {}

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }

        @Override public boolean equals(Object o) {
            if (!(o instanceof TestStatus)) return false;
            TestStatus other = (TestStatus) o;
            return level == other.level &&
                    timestamp == other.timestamp &&
                    Objects.equals(message, other.message) &&
                    Objects.equals(throwable, other.throwable) &&
                    Objects.equals(origin, other.origin);
        }

        @Override public int hashCode() {
            return Objects.hash(level, timestamp, message, throwable, origin);
        }
    }

    /** Minimal {@link StatusManager} implementation that stores statuses in memory. */
    static class TestStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listeners = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        @Override public int getCount() { return statusList.size(); }

        @Override public boolean add(StatusListener listener) {
            return listeners.add(listener);
        }

        @Override public void remove(StatusListener listener) {
            listeners.remove(listener);
        }

        @Override public void clear() { statusList.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listeners);
        }
    }

    /** Very small {@link Context} implementation that only supplies a {@link StatusManager}. */
    static class TestContext implements Context {
        private final StatusManager statusManager;

        TestContext(StatusManager statusManager) { this.statusManager = statusManager; }

        @Override public StatusManager getStatusManager() { return statusManager; }

        /* The rest of the Context contract is irrelevant for the tests – return defaults / no‑ops */
        @Override public Object getObject(String key) { return null; }

        @Override public void putObject(String key, Object value) {}

        @Override public String getProperty(String key) { return null; }

        @Override public void putProperty(String key, String value) {}

        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }

        @Override public String getName() { return "test-context"; }

        @Override public void setName(String name) {}

        @Override public long getBirthTime() { return System.currentTimeMillis(); }

        @Override public Object getConfigurationLock() { return new Object(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }

        @Override public ExecutorService getExecutorService() { return null; }

        @Override public ExecutorService getAlternateExecutorService() { return null; }

        @Override public void register(LifeCycle component) {}

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for static helper methods                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContextHasStatusListener_NoManager() {
        Context ctx = new TestContext(null); // getStatusManager() returns null
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_EmptyListenerList() {
        TestStatusManager sm = new TestStatusManager(); // listeners list empty
        Context ctx = new TestContext(sm);
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_WithListener() {
        TestStatusManager sm = new TestStatusManager();
        sm.add(new StatusListener() {}); // anonymous listener
        Context ctx = new TestContext(sm);
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testFilterStatusListByTimeThreshold() {
        long now = System.currentTimeMillis();
        List<Status> raw = Arrays.asList(
                new TestStatus(Status.INFO, now - 1000, "old"),
                new TestStatus(Status.WARN, now, "now"),
                new TestStatus(Status.ERROR, now + 500, "future")
        );

        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, now);
        assertEquals(2, filtered.size());
        assertTrue(filtered.stream().allMatch(s -> s.getTimestamp() >= now));
    }

    /* --------------------------------------------------------------------- */
    /*  Tests for instance behaviour                                          */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddStatus_StoresInManager() {
        TestStatusManager sm = new TestStatusManager();
        StatusUtil util = new StatusUtil(sm);
        Status s = new TestStatus(Status.INFO, System.currentTimeMillis(), "msg");
        util.addStatus(s);
        assertEquals(1, sm.getCount());
        assertSame(s, sm.getCopyOfStatusList().get(0));
    }

    @Test
    public void testHasXMLParsingErrors_TrueWhenMatch() {
        TestStatusManager sm = new TestStatusManager();
        long ts = System.currentTimeMillis();
        sm.add(new TestStatus(Status.ERROR, ts, CoreConstants.XML_PARSING + " – unexpected token"));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.hasXMLParsingErrors(ts - 10));
    }

    @Test
    public void testHasXMLParsingErrors_FalseWhenLevelMismatch() {
        TestStatusManager sm = new TestStatusManager();
        long ts = System.currentTimeMillis();
        sm.add(new TestStatus(Status.WARN, ts, CoreConstants.XML_PARSING + " warning"));
        StatusUtil util = new StatusUtil(sm);
        assertFalse(util.hasXMLParsingErrors(ts - 10));
    }

    @Test
    public void testNoXMLParsingErrorsOccurred() {
        TestStatusManager sm = new TestStatusManager();
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.noXMLParsingErrorsOccurred(0));
        sm.add(new TestStatus(Status.ERROR, System.currentTimeMillis(),
                CoreConstants.XML_PARSING + " problem"));
        assertFalse(util.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void testGetHighestLevel() {
        TestStatusManager sm = new TestStatusManager();
        long now = System.currentTimeMillis();
        sm.add(new TestStatus(Status.INFO, now - 100, "info"));
        sm.add(new TestStatus(Status.WARN, now - 50, "warn"));
        sm.add(new TestStatus(Status.ERROR, now, "error"));
        StatusUtil util = new StatusUtil(sm);
        assertEquals(Status.ERROR, util.getHighestLevel(now - 200)); // all three
        assertEquals(Status.WARN, util.getHighestLevel(now - 75));  // info + warn
        assertEquals(Status.INFO, util.getHighestLevel(now - 150)); // only info
    }

    @Test
    public void testIsErrorFree() {
        TestStatusManager sm = new TestStatusManager();
        long now = System.currentTimeMillis();
        sm.add(new TestStatus(Status.WARN, now, "warn"));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.isErrorFree(now - 10));
        sm.add(new TestStatus(Status.ERROR, now + 1, "error"));
        assertFalse(util.isErrorFree(now - 10));
    }

    @Test
    public void testIsWarningOrErrorFree() {
        TestStatusManager sm = new TestStatusManager();
        long now = System.currentTimeMillis();
        sm.add(new TestStatus(Status.INFO, now, "info"));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.isWarningOrErrorFree(now - 10));

        sm.add(new TestStatus(Status.WARN, now + 1, "warn"));
        assertFalse(util.isWarningOrErrorFree(now - 10));
    }

    @Test
    public void testContainsMatch_WithLevelAndThreshold() {
        TestStatusManager sm = new TestStatusManager();
        long now = System.currentTimeMillis();
        sm.add(new TestStatus(Status.ERROR, now - 100, "critical failure"));
        sm.add(new TestStatus(Status.ERROR, now, "critical error"));
        sm.add(new TestStatus(Status.WARN, now, "warning"));
        StatusUtil util = new StatusUtil(sm);

        // regex looks for "critical" at start of message
        assertTrue(util.containsMatch(now - 50, Status.ERROR, "^critical"));
        // threshold excludes the earlier error
        assertTrue(util.containsMatch(now, Status.ERROR, "^critical"));
        // level mismatch should yield false
        assertFalse(util.containsMatch(now, Status.WARN, "^critical"));
    }

    @Test
    public void testContainsMatch_NoLevel() {
        TestStatusManager sm = new TestStatusManager();
        sm.add(new TestStatus(Status.INFO, System.currentTimeMillis(), "startup complete"));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.containsMatch("^startup"));
        assertFalse(util.containsMatch("^shutdown"));
    }

    @Test
    public void testLevelCount() {
        TestStatusManager sm = new TestStatusManager();
        long base = System.currentTimeMillis();
        sm.add(new TestStatus(Status.INFO, base, "i1"));
        sm.add(new TestStatus(Status.INFO, base + 1, "i2"));
        sm.add(new TestStatus(Status.WARN, base + 2, "w1"));
        sm.add(new TestStatus(Status.ERROR, base + 3, "e1"));
        StatusUtil util = new StatusUtil(sm);

        assertEquals(2, util.levelCount(Status.INFO, base));
        assertEquals(1, util.levelCount(Status.WARN, base));
        assertEquals(1, util.levelCount(Status.ERROR, base));
        // threshold after the WARN entry
        assertEquals(1, util.levelCount(Status.INFO, base + 2));
    }

    @Test
    public void testMatchCount() {
        TestStatusManager sm = new TestStatusManager();
        sm.add(new TestStatus(Status.INFO, System.currentTimeMillis(), "alpha"));
        sm.add(new TestStatus(Status.WARN, System.currentTimeMillis(), "alphabet"));
        sm.add(new TestStatus(Status.ERROR, System.currentTimeMillis(), "beta"));
        StatusUtil util = new StatusUtil(sm);

        // "^alpha" matches both "alpha" and "alphabet"
        assertEquals(2, util.matchCount("^alpha"));
        // "^beta" matches only one
        assertEquals(1, util.matchCount("^beta"));
        // no match
        assertEquals(0, util.matchCount("^gamma"));
    }

    @Test
    public void testContainsException_NoMsgRegex() {
        TestStatusManager sm = new TestStatusManager();
        Throwable cause = new IllegalArgumentException("bad arg");
        Throwable top = new RuntimeException("wrapper", cause);
        sm.add(new TestStatus(Status.ERROR, System.currentTimeMillis(), "exception", top));
        StatusUtil util = new StatusUtil(sm);

        assertTrue(util.containsException(IllegalArgumentException.class));
        assertTrue(util.containsException(RuntimeException.class));
        assertFalse(util.containsException(NullPointerException.class));
    }

    @Test
    public void testContainsException_WithMsgRegex() {
        TestStatusManager sm = new TestStatusManager();
        Throwable ex = new IllegalStateException("state is invalid");
        sm.add(new TestStatus(Status.ERROR, System.currentTimeMillis(), "exception", ex));
        StatusUtil util = new StatusUtil(sm);

        assertTrue(util.containsException(IllegalStateException.class, "^state"));
        assertFalse(util.containsException(IllegalStateException.class, "^other"));
    }

    @Test
    public void testTimeOfLastReset_Found() {
        TestStatusManager sm = new TestStatusManager();
        long t1 = 1000L;
        long t2 = 2000L;
        sm.add(new TestStatus(Status.INFO, t1, "some msg"));
        sm.add(new TestStatus(Status.INFO, t2, CoreConstants.RESET_MSG_PREFIX));
        sm.add(new TestStatus(Status.INFO, 3000L, "after reset"));
        StatusUtil util = new StatusUtil(sm);
        assertEquals(t2, util.timeOfLastReset());
    }

    @Test
    public void testTimeOfLastReset_NotFound() {
        TestStatusManager sm = new TestStatusManager();
        sm.add(new TestStatus(Status.INFO, 123L, "no reset here"));
        StatusUtil util = new StatusUtil(sm);
        assertEquals(-1L, util.timeOfLastReset());
    }

    @Test
    public void testDiff_NoDifferences() {
        TestStatus s1 = new TestStatus(Status.WARN, 100L, "msg");
        TestStatus s2 = new TestStatus(Status.WARN, 100L, "msg");
        String diff = StatusUtil.diff(s1, s2);
        assertEquals("", diff);
    }

    @Test
    public void testDiff_WithDifferences() {
        TestStatus left = new TestStatus(Status.INFO, 100L, "left");
        TestStatus right = new TestStatus(Status.ERROR, 200L, "right");
        String diff = StatusUtil.diff(left, right);
        // Expected parts (order as built in the method)
        assertTrue(diff.contains(" left.level " + Status.INFO + " != right.level " + Status.ERROR));
        assertTrue(diff.contains(" left.timestamp 100 != right.timestamp 200"));
        assertTrue(diff.contains(" left.message left != right.message right"));
    }
}
