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

    /* ------------------------------------------------------------
     *  Minimal concrete implementations of the library interfaces
     * ------------------------------------------------------------ */

    /** Simple immutable {@link Status} implementation used only for testing. */
    static class SimpleStatus implements Status {
        private final int level;
        private final String message;
        private final long timestamp;
        private final Throwable throwable;
        private final Object origin;

        SimpleStatus(int level, String message) {
            this(level, message, System.currentTimeMillis(), null, null);
        }

        SimpleStatus(int level, String message, long timestamp) {
            this(level, message, timestamp, null, null);
        }

        SimpleStatus(int level, String message, Throwable t) {
            this(level, message, System.currentTimeMillis(), t, null);
        }

        SimpleStatus(int level, String message, long timestamp, Throwable t, Object origin) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
            this.throwable = t;
            this.origin = origin;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return origin; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return timestamp; }

        // Unused methods – provide trivial implementations
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) { /* no‑op */ }
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
        @Override public int INFO() { return Status.INFO; }
        @Override public int WARN() { return Status.WARN; }
        @Override public int ERROR() { return Status.ERROR; }
        @Override public Long getDate() { return timestamp; }
    }

    /** Simple {@link StatusManager} that stores statuses and listeners in memory. */
    static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listeners = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statusList); }
        @Override public int getCount() { return statusList.size(); }
        @Override public boolean add(StatusListener listener) { return listeners.add(listener); }
        @Override public void remove(StatusListener listener) { listeners.remove(listener); }
        @Override public void clear() { statusList.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(listeners); }
    }

    /** Simple {@link Context} that only returns a supplied {@link StatusManager}. */
    static class SimpleContext implements Context {
        private final StatusManager sm;

        SimpleContext(StatusManager sm) {
            this.sm = sm;
        }

        @Override public StatusManager getStatusManager() { return sm; }

        // The remaining methods of Context / PropertyContainer are not required for the tests.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "test-context"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public ReentrantLock getConfigurationLock() { return new ReentrantLock(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return Executors.newSingleThreadScheduledExecutor(); }
        @Override public ExecutorService getExecutorService() { return Executors.newSingleThreadExecutor(); }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* ------------------------------------------------------------
     *  Test cases
     * ------------------------------------------------------------ */

    @Test
    public void testContextHasStatusListener_trueAndFalse() {
        SimpleStatusManager smWithListener = new SimpleStatusManager();
        smWithListener.add(new StatusListener() {}); // anonymous listener
        SimpleContext ctxWith = new SimpleContext(smWithListener);
        assertTrue(StatusUtil.contextHasStatusListener(ctxWith));

        SimpleStatusManager smWithout = new SimpleStatusManager();
        SimpleContext ctxWithout = new SimpleContext(smWithout);
        assertFalse(StatusUtil.contextHasStatusListener(ctxWithout));

        // null StatusManager should also return false
        SimpleContext ctxNull = new SimpleContext(null);
        assertFalse(StatusUtil.contextHasStatusListener(ctxNull));
    }

    @Test
    public void testFilterStatusListByTimeThreshold() {
        long now = System.currentTimeMillis();
        List<Status> raw = Arrays.asList(
                new SimpleStatus(Status.INFO, "old", now - 1000),
                new SimpleStatus(Status.WARN, "new", now + 10)
        );
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, now);
        assertEquals(1, filtered.size());
        assertEquals("new", filtered.get(0).getMessage());
    }

    @Test
    public void testAddInfoWarnError() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);

        util.addInfo(this, "info message");
        util.addWarn(this, "warn message");
        util.addError(this, "error message", new IllegalArgumentException("bad"));

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(3, list.size());

        assertEquals(Status.INFO, list.get(0).getLevel());
        assertEquals("info message", list.get(0).getMessage());

        assertEquals(Status.WARN, list.get(1).getLevel());
        assertEquals("warn message", list.get(1).getMessage());

        assertEquals(Status.ERROR, list.get(2).getLevel());
        assertEquals("error message", list.get(2).getMessage());
        assertTrue(list.get(2).getThrowable() instanceof IllegalArgumentException);
    }

    @Test
    public void testHasXMLParsingErrors_andNoXMLParsingErrorsOccurred() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long now = System.currentTimeMillis();

        // status that does NOT contain XML parsing text
        sm.add(new SimpleStatus(Status.ERROR, "some other error", now));

        // status that contains XML parsing prefix
        sm.add(new SimpleStatus(Status.ERROR, CoreConstants.XML_PARSING + " malformed", now + 5));

        assertTrue(util.hasXMLParsingErrors(now));
        assertFalse(util.noXMLParsingErrorsOccurred(now));
    }

    @Test
    public void testGetHighestLevel_andIsErrorFree_andIsWarningOrErrorFree() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long base = System.currentTimeMillis();

        sm.add(new SimpleStatus(Status.INFO, "info", base));
        sm.add(new SimpleStatus(Status.WARN, "warn", base + 1));
        sm.add(new SimpleStatus(Status.ERROR, "error", base + 2));

        assertEquals(Status.ERROR, util.getHighestLevel(base));
        assertFalse(util.isErrorFree(base));
        assertFalse(util.isWarningOrErrorFree(base));

        // threshold after the error -> only WARN and INFO left
        long afterError = base + 3;
        assertEquals(Status.WARN, util.getHighestLevel(afterError));
        assertTrue(util.isErrorFree(afterError));
        assertTrue(util.isWarningOrErrorFree(afterError));
    }

    @Test
    public void testContainsMatch_withLevelAndRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long base = System.currentTimeMillis();

        sm.add(new SimpleStatus(Status.INFO, "alpha", base));
        sm.add(new SimpleStatus(Status.WARN, "beta", base));
        sm.add(new SimpleStatus(Status.ERROR, "gamma", base));

        // exact level + regex match
        assertTrue(util.containsMatch(base, Status.WARN, "b.*"));
        // level mismatch -> should be false even if regex would match another level
        assertFalse(util.containsMatch(base, Status.INFO, "b.*"));
        // regex that does not match any message
        assertFalse(util.containsMatch(base, Status.ERROR, "zzz"));
    }

    @Test
    public void testContainsMatch_withoutThreshold() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.INFO, "first"));
        sm.add(new SimpleStatus(Status.WARN, "second"));
        assertTrue(util.containsMatch(Status.WARN, "sec.*"));
        assertFalse(util.containsMatch(Status.ERROR, "first"));
    }

    @Test
    public void testContainsMatch_regexOnly() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.INFO, "apple"));
        sm.add(new SimpleStatus(Status.WARN, "apricot"));
        assertTrue(util.containsMatch("ap.*"));
        assertFalse(util.containsMatch("banana"));
    }

    @Test
    public void testLevelCount() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long now = System.currentTimeMillis();

        sm.add(new SimpleStatus(Status.INFO, "i1", now));
        sm.add(new SimpleStatus(Status.INFO, "i2", now + 1));
        sm.add(new SimpleStatus(Status.WARN, "w1", now + 2));
        sm.add(new SimpleStatus(Status.ERROR, "e1", now + 3));

        assertEquals(2, util.levelCount(Status.INFO, now));
        assertEquals(1, util.levelCount(Status.WARN, now));
        assertEquals(1, util.levelCount(Status.ERROR, now));
        // threshold after all entries -> zero
        assertEquals(0, util.levelCount(Status.INFO, now + 10));
    }

    @Test
    public void testMatchCount() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.INFO, "one"));
        sm.add(new SimpleStatus(Status.WARN, "two"));
        sm.add(new SimpleStatus(Status.ERROR, "one more"));
        assertEquals(2, util.matchCount("one.*"));
        assertEquals(0, util.matchCount("three"));
    }

    @Test
    public void testContainsException_withoutMsgRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);

        Exception root = new IllegalStateException("root cause");
        Exception wrapper = new RuntimeException("wrapper", root);
        sm.add(new SimpleStatus(Status.ERROR, "exception occurred", wrapper));

        assertTrue(util.containsException(IllegalStateException.class));
        assertTrue(util.containsException(RuntimeException.class));
        assertFalse(util.containsException(NullPointerException.class));
    }

    @Test
    public void testContainsException_withMsgRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);

        Exception e = new IllegalArgumentException("bad argument: 42");
        sm.add(new SimpleStatus(Status.ERROR, "bad arg", e));

        assertTrue(util.containsException(IllegalArgumentException.class, "bad argument:.*"));
        assertFalse(util.containsException(IllegalArgumentException.class, "something else"));
    }

    @Test
    public void testTimeOfLastReset() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long now = System.currentTimeMillis();

        // No reset message – expect -1
        sm.add(new SimpleStatus(Status.INFO, "normal", now));
        assertEquals(-1L, util.timeOfLastReset());

        // Add a reset message
        sm.add(new SimpleStatus(Status.INFO, CoreConstants.RESET_MSG_PREFIX, now + 10));
        sm.add(new SimpleStatus(Status.INFO, "after reset", now + 20));

        assertEquals(now + 10, util.timeOfLastReset());
    }

    @Test
    public void testDiff_allDifferences() {
        Status left = new SimpleStatus(Status.INFO, "msg1", 1000L);
        Status right = new SimpleStatus(Status.WARN, "msg2", 2000L);
        String diff = StatusUtil.diff(left, right);
        assertTrue(diff.contains("left.level"));
        assertTrue(diff.contains("right.level"));
        assertTrue(diff.contains("left.timestamp"));
        assertTrue(diff.contains("right.timestamp"));
        assertTrue(diff.contains("left.message"));
        assertTrue(diff.contains("right.message"));
    }

    @Test
    public void testDiff_noDifferences() {
        Status s1 = new SimpleStatus(Status.INFO, "same", 1234L);
        Status s2 = new SimpleStatus(Status.INFO, "same", 1234L);
        String diff = StatusUtil.diff(s1, s2);
        assertEquals("", diff);
    }
}
