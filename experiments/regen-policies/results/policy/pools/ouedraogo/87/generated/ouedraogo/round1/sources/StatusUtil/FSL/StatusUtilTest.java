package ch.qos.logback.core.status;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.*;

import static org.junit.Assert.*;

public class StatusUtilTest {

    /* -------------------------------------------------------------
     * Minimal concrete implementations of library interfaces
     * ------------------------------------------------------------- */

    /** Simple {@link Status} implementation used only for testing. */
    static class TestStatus implements Status {
        private final int level;
        private final String message;
        private final Throwable throwable;
        private final long timestamp;
        private final Object origin;
        private final List<Status> children = new ArrayList<>();

        TestStatus(int level, String message) {
            this(level, message, null, System.currentTimeMillis(), null);
        }

        TestStatus(int level, String message, Throwable t) {
            this(level, message, t, System.currentTimeMillis(), null);
        }

        TestStatus(int level, String message, Throwable t, long ts, Object origin) {
            this.level = level;
            this.message = message;
            this.throwable = t;
            this.timestamp = ts;
            this.origin = origin;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return origin; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public Long getDate() { return null; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return !children.isEmpty(); }

        @Override public void add(Status child) { children.add(child); }

        @Override public boolean remove(Status child) { return children.remove(child); }

        @Override public Iterator<Status> iterator() { return children.iterator(); }

        // The constants defined in the Status interface
        @Override public int INFO() { return INFO; }

        @Override public int WARN() { return WARN; }

        @Override public int ERROR() { return ERROR; }
    }

    /** Simple {@link StatusManager} implementation that stores statuses in memory. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listeners = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }

        @Override public int getCount() { return statusList.size(); }

        @Override public boolean add(StatusListener listener) { return listeners.add(listener); }

        @Override public void remove(StatusListener listener) { listeners.remove(listener); }

        @Override public void clear() { statusList.clear(); listeners.clear(); }

        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(listeners); }
    }

    /** Very small {@link Context} implementation that only supplies a {@link StatusManager}. */
    static class SimpleContext implements Context {
        private final StatusManager sm = new SimpleStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }

        // ----- the remaining Context methods are not needed for the tests -----
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }
        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }
        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }
        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }
        @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) { throw new UnsupportedOperationException(); }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** Minimal {@link StatusListener} implementation – only needed for the static helper test. */
    static class DummyListener implements StatusListener {
        @Override public void addStatusEvent(Status status) { }
    }

    /* -------------------------------------------------------------
     * Helper methods
     * ------------------------------------------------------------- */

    private StatusUtil createUtilWith(Status... statuses) {
        SimpleStatusManager sm = new SimpleStatusManager();
        for (Status s : statuses) {
            sm.add(s);
        }
        return new StatusUtil(sm);
    }

    private long now() {
        return System.currentTimeMillis();
    }

    /* -------------------------------------------------------------
     * Tests for static helper methods
     * ------------------------------------------------------------- */

    @Test
    public void testContextHasStatusListener_NoManager() {
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            // other methods are irrelevant for this test
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) {}
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) {}
            @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) {}
            @Override public long getBirthTime() { return 0; }
            @Override public ReentrantLock getConfigurationLock() { return null; }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_EmptyList() {
        SimpleContext ctx = new SimpleContext();
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_WithListener() {
        SimpleContext ctx = new SimpleContext();
        ctx.getStatusManager().add(new DummyListener());
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    /* -------------------------------------------------------------
     * Tests for filterStatusListByTimeThreshold
     * ------------------------------------------------------------- */

    @Test
    public void testFilterStatusListByTimeThreshold() {
        long base = now();
        Status s1 = new TestStatus(Status.INFO, "old") {
            @Override public long getTimestamp() { return base - 1000; }
        };
        Status s2 = new TestStatus(Status.WARN, "new") {
            @Override public long getTimestamp() { return base + 10; }
        };
        List<Status> raw = Arrays.asList(s1, s2);
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, base);
        assertEquals(1, filtered.size());
        assertEquals("new", filtered.get(0).getMessage());
    }

    /* -------------------------------------------------------------
     * Tests for addInfo / addWarn / addError
     * ------------------------------------------------------------- */

    @Test
    public void testAddInfoWarnError() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);

        util.addInfo(this, "info-msg");
        util.addWarn(this, "warn-msg");
        Exception ex = new IllegalArgumentException("bad");
        util.addError(this, "error-msg", ex);

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(3, list.size());

        assertEquals(Status.INFO, list.get(0).getLevel());
        assertEquals("info-msg", list.get(0).getMessage());

        assertEquals(Status.WARN, list.get(1).getLevel());
        assertEquals("warn-msg", list.get(1).getMessage());

        assertEquals(Status.ERROR, list.get(2).getLevel());
        assertEquals("error-msg", list.get(2).getMessage());
        assertEquals(ex, list.get(2).getThrowable());
    }

    /* -------------------------------------------------------------
     * Tests for XML parsing error detection
     * ------------------------------------------------------------- */

    @Test
    public void testHasXMLParsingErrors() {
        long now = now();
        Status xmlError = new TestStatus(Status.ERROR, CoreConstants.XML_PARSING + " something");
        Status otherError = new TestStatus(Status.ERROR, "some other error");
        StatusUtil util = createUtilWith(xmlError, otherError);

        assertTrue(util.hasXMLParsingErrors(now - 1));
        assertFalse(util.hasXMLParsingErrors(now + 1)); // threshold after both timestamps
        assertTrue(util.noXMLParsingErrorsOccurred(now + 1) == false);
    }

    /* -------------------------------------------------------------
     * Tests for highest level / error‑free helpers
     * ------------------------------------------------------------- */

    @Test
    public void testGetHighestLevelAndErrorFreeChecks() {
        long base = now();
        Status sInfo = new TestStatus(Status.INFO, "info") {
            @Override public long getTimestamp() { return base; }
        };
        Status sWarn = new TestStatus(Status.WARN, "warn") {
            @Override public long getTimestamp() { return base + 5; }
        };
        Status sError = new TestStatus(Status.ERROR, "error") {
            @Override public long getTimestamp() { return base + 10; }
        };

        StatusUtil util = createUtilWith(sInfo, sWarn, sError);

        assertEquals(Status.ERROR, util.getHighestLevel(base));
        assertFalse(util.isErrorFree(base));
        assertFalse(util.isWarningOrErrorFree(base));

        // Using a threshold that excludes the error status
        assertEquals(Status.WARN, util.getHighestLevel(base + 5));
        assertTrue(util.isErrorFree(base + 5));
        assertTrue(util.isWarningOrErrorFree(base + 5));
    }

    /* -------------------------------------------------------------
     * Tests for containsMatch (various overloads)
     * ------------------------------------------------------------- */

    @Test
    public void testContainsMatchWithLevelAndThreshold() {
        long base = now();
        Status s1 = new TestStatus(Status.WARN, "pattern-123") {
            @Override public long getTimestamp() { return base; }
        };
        Status s2 = new TestStatus(Status.WARN, "no-match") {
            @Override public long getTimestamp() { return base + 100; }
        };
        StatusUtil util = createUtilWith(s1, s2);

        assertTrue(util.containsMatch(base, Status.WARN, "pattern-\\d+"));
        assertFalse(util.containsMatch(base + 50, Status.WARN, "pattern-\\d+")); // s1 filtered out
        assertTrue(util.containsMatch(Status.WARN, "pattern-\\d+"));
        assertTrue(util.containsMatch("pattern-\\d+"));
    }

    /* -------------------------------------------------------------
     * Tests for levelCount and matchCount
     * ------------------------------------------------------------- */

    @Test
    public void testLevelCountAndMatchCount() {
        long base = now();
        Status s1 = new TestStatus(Status.INFO, "alpha") {
            @Override public long getTimestamp() { return base; }
        };
        Status s2 = new TestStatus(Status.INFO, "beta") {
            @Override public long getTimestamp() { return base + 1; }
        };
        Status s3 = new TestStatus(Status.WARN, "alpha-beta") {
            @Override public long getTimestamp() { return base + 2; }
        };
        StatusUtil util = createUtilWith(s1, s2, s3);

        assertEquals(2, util.levelCount(Status.INFO, base));
        assertEquals(1, util.levelCount(Status.WARN, base));
        assertEquals(2, util.matchCount("alpha.*"));
        assertEquals(1, util.matchCount("beta"));
    }

    /* -------------------------------------------------------------
     * Tests for containsException (with and without message regex)
     * ------------------------------------------------------------- */

    @Test
    public void testContainsException() {
        Exception root = new IllegalArgumentException("root cause");
        Exception wrapper = new RuntimeException("wrapper", root);
        Status s = new TestStatus(Status.ERROR, "exception test", wrapper);
        StatusUtil util = createUtilWith(s);

        assertTrue(util.containsException(IllegalArgumentException.class));
        assertTrue(util.containsException(RuntimeException.class));
        assertFalse(util.containsException(NullPointerException.class));

        // message regex
        assertTrue(util.containsException(IllegalArgumentException.class, "root.*"));
        assertFalse(util.containsException(IllegalArgumentException.class, "nope"));
    }

    /* -------------------------------------------------------------
     * Tests for timeOfLastReset
     * ------------------------------------------------------------- */

    @Test
    public void testTimeOfLastReset() {
        long t1 = now();
        Status reset1 = new TestStatus(Status.INFO, CoreConstants.RESET_MSG_PREFIX) {
            @Override public long getTimestamp() { return t1; }
        };
        Status other = new TestStatus(Status.INFO, "something else") {
            @Override public long getTimestamp() { return t1 + 10; }
        };
        long t2 = t1 + 20;
        Status reset2 = new TestStatus(Status.INFO, CoreConstants.RESET_MSG_PREFIX) {
            @Override public long getTimestamp() { return t2; }
        };

        StatusUtil util = createUtilWith(other, reset1, reset2);
        assertEquals(t2, util.timeOfLastReset());
    }

    @Test
    public void testTimeOfLastResetWhenAbsent() {
        StatusUtil util = createUtilWith(new TestStatus(Status.INFO, "no reset"));
        assertEquals(-1L, util.timeOfLastReset());
    }

    /* -------------------------------------------------------------
     * Tests for diff
     * ------------------------------------------------------------- */

    @Test
    public void testDiffAllFieldsDiffer() {
        Status left = new TestStatus(Status.INFO, "msg1", null, 1000L, null);
        Status right = new TestStatus(Status.ERROR, "msg2", null, 2000L, null);
        String diff = StatusUtil.diff(left, right);

        assertTrue(diff.contains("left.level " + Status.INFO));
        assertTrue(diff.contains("right.level " + Status.ERROR));
        assertTrue(diff.contains("left.timestamp 1000"));
        assertTrue(diff.contains("right.timestamp 2000"));
        assertTrue(diff.contains("left.message msg1"));
        assertTrue(diff.contains("right.message msg2"));
    }

    @Test
    public void testDiffNoDifferences() {
        Status s1 = new TestStatus(Status.WARN, "same", null, 1234L, null);
        Status s2 = new TestStatus(Status.WARN, "same", null, 1234L, null);
        assertEquals("", StatusUtil.diff(s1, s2));
    }
}
