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
import java.util.concurrent.*;
import java.util.concurrent.locks.ReentrantLock;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class StatusUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper concrete implementations                                        */
    /* --------------------------------------------------------------------- */

    /** Very small {@link Status} implementation used only for testing. */
    static class SimpleStatus implements Status {
        private final int level;
        private final long timestamp;
        private final String message;
        private final Throwable throwable;

        SimpleStatus(int level, String message) {
            this(level, message, null, System.currentTimeMillis());
        }

        SimpleStatus(int level, String message, Throwable throwable) {
            this(level, message, throwable, System.currentTimeMillis());
        }

        SimpleStatus(int level, String message, Throwable throwable, long timestamp) {
            this.level = level;
            this.message = message;
            this.throwable = throwable;
            this.timestamp = timestamp;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return this; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public Long getDate() { return timestamp; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }
    }

    /** Very small {@link StatusManager} implementation used only for testing. */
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

    /** Minimal {@link Context} implementation that only returns a {@link StatusManager}. */
    static class SimpleContext implements Context {
        private final StatusManager statusManager;

        SimpleContext(StatusManager sm) {
            this.statusManager = sm;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }
        // The rest of the Context contract is not needed for the tests.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "testContext"; }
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
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /* --------------------------------------------------------------------- */
    /* Tests for static utility methods                                      */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContextHasStatusListener_NoManager() {
        Context ctx = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            // other methods not needed for this test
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
            @Override public void register(LifeCycle component) {}
            @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) {}
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
        };
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_WithEmptyListenerList() {
        SimpleStatusManager sm = new SimpleStatusManager(); // no listeners added
        SimpleContext ctx = new SimpleContext(sm);
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_WithListeners() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusListener dummy = new StatusListener() { };
        sm.add(dummy);
        SimpleContext ctx = new SimpleContext(sm);
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testFilterStatusListByTimeThreshold() throws InterruptedException {
        long now = System.currentTimeMillis();
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "msg1", null, now - 1000);
        SimpleStatus s2 = new SimpleStatus(Status.WARN, "msg2", null, now + 1000);
        List<Status> raw = Arrays.asList(s1, s2);

        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, now);
        assertEquals(1, filtered.size());
        assertSame(s2, filtered.get(0));
    }

    /* --------------------------------------------------------------------- */
    /* Tests for instance methods                                            */
    /* --------------------------------------------------------------------- */

    @Test
    public void testAddInfoWarnError() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);

        Object caller = this;
        util.addInfo(caller, "info message");
        util.addWarn(caller, "warn message");
        util.addError(caller, "error message", new IllegalStateException("boom"));

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals(3, list.size());

        // we rely on the concrete classes (InfoStatus, WarnStatus, ErrorStatus) having the appropriate level constants
        assertEquals(Status.INFO, list.get(0).getLevel());
        assertEquals("info message", list.get(0).getMessage());

        assertEquals(Status.WARN, list.get(1).getLevel());
        assertEquals("warn message", list.get(1).getMessage());

        assertEquals(Status.ERROR, list.get(2).getLevel());
        assertEquals("error message", list.get(2).getMessage());
        assertTrue(list.get(2).getThrowable() instanceof IllegalStateException);
    }

    @Test
    public void testHasXMLParsingErrors() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long now = System.currentTimeMillis();

        // non‑XML error
        sm.add(new SimpleStatus(Status.ERROR, "some other error", null, now));

        // XML parsing error (message starts with the constant)
        sm.add(new SimpleStatus(Status.ERROR, CoreConstants.XML_PARSING + ": unexpected token", null, now));

        assertTrue(util.hasXMLParsingErrors(now - 10));
        assertFalse(util.noXMLParsingErrorsOccurred(now - 10));
    }

    @Test
    public void testGetHighestLevelAndErrorFreeChecks() throws InterruptedException {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long base = System.currentTimeMillis();

        sm.add(new SimpleStatus(Status.INFO, "info1", null, base));
        Thread.sleep(5);
        long later = System.currentTimeMillis();
        sm.add(new SimpleStatus(Status.WARN, "warn1", null, later));
        sm.add(new SimpleStatus(Status.ERROR, "error1", null, later + 1));

        // threshold before any status
        assertEquals(Status.INFO, util.getHighestLevel(0));
        assertTrue(util.isErrorFree(0));
        assertTrue(util.isWarningOrErrorFree(0));

        // threshold after INFO but before WARN
        assertEquals(Status.WARN, util.getHighestLevel(base + 1));
        assertTrue(util.isErrorFree(base + 1));
        assertFalse(util.isWarningOrErrorFree(base + 1));

        // threshold after WARN but before ERROR
        assertEquals(Status.ERROR, util.getHighestLevel(later));
        assertFalse(util.isErrorFree(later));
        assertFalse(util.isWarningOrErrorFree(later));
    }

    @Test
    public void testContainsMatchVariants() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long now = System.currentTimeMillis();

        sm.add(new SimpleStatus(Status.INFO, "alpha123", null, now));
        sm.add(new SimpleStatus(Status.WARN, "beta456", null, now));
        sm.add(new SimpleStatus(Status.ERROR, "gamma789", null, now));

        // level‑specific match
        assertTrue(util.containsMatch(Status.WARN, "beta.*"));
        assertFalse(util.containsMatch(Status.INFO, "beta.*"));

        // thresholded match (using a future threshold – should be empty)
        assertFalse(util.containsMatch(now + 1000, Status.INFO, "alpha.*"));

        // regex without level
        assertTrue(util.containsMatch("gamma.*"));
    }

    @Test
    public void testLevelCountAndMatchCount() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long now = System.currentTimeMillis();

        sm.add(new SimpleStatus(Status.INFO, "msgA", null, now));
        sm.add(new SimpleStatus(Status.INFO, "msgB", null, now + 10));
        sm.add(new SimpleStatus(Status.WARN, "msgC", null, now + 20));
        sm.add(new SimpleStatus(Status.ERROR, "msgD", null, now + 30));

        // count INFO after a threshold that excludes the first INFO
        assertEquals(1, util.levelCount(Status.INFO, now + 5));

        // total WARN count (no threshold)
        assertEquals(1, util.levelCount(Status.WARN, 0));

        // regex match count across all statuses
        assertEquals(2, util.matchCount("msg[AB].*"));
    }

    @Test
    public void testContainsExceptionWithAndWithoutMessageRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long now = System.currentTimeMillis();

        IllegalArgumentException leaf = new IllegalArgumentException("leaf message");
        RuntimeException middle = new RuntimeException("middle message", leaf);
        Exception top = new Exception("top message", middle);
        sm.add(new SimpleStatus(Status.ERROR, "exception test", top, now));

        // check by type only
        assertTrue(util.containsException(IllegalArgumentException.class));

        // check with message regex that matches leaf
        assertTrue(util.containsException(IllegalArgumentException.class, "leaf.*"));

        // regex that does NOT match
        assertFalse(util.containsException(IllegalArgumentException.class, "nope.*"));
    }

    @Test
    public void testTimeOfLastReset() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        long now = System.currentTimeMillis();

        // some unrelated status
        sm.add(new SimpleStatus(Status.INFO, "some info", null, now - 100));

        // reset status
        sm.add(new SimpleStatus(Status.INFO, CoreConstants.RESET_MSG_PREFIX, null, now));

        // another status after reset
        sm.add(new SimpleStatus(Status.WARN, "later", null, now + 100));

        assertEquals(now, util.timeOfLastReset());
    }

    @Test
    public void testTimeOfLastResetWhenAbsent() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.INFO, "nothing special", null, System.currentTimeMillis()));
        assertEquals(-1L, util.timeOfLastReset());
    }

    @Test
    public void testDiffProducesExpectedString() {
        long t1 = 1000L;
        long t2 = 2000L;
        SimpleStatus left = new SimpleStatus(Status.WARN, "leftMsg", null, t1);
        SimpleStatus right = new SimpleStatus(Status.ERROR, "rightMsg", null, t2);

        String diff = StatusUtil.diff(left, right);
        // All three fields differ
        assertTrue(diff.contains("left.level"));
        assertTrue(diff.contains("left.timestamp"));
        assertTrue(diff.contains("left.message"));
        // Ensure the exact values appear
        assertTrue(diff.contains(String.valueOf(Status.WARN)));
        assertTrue(diff.contains(String.valueOf(Status.ERROR)));
        assertTrue(diff.contains(String.valueOf(t1)));
        assertTrue(diff.contains(String.valueOf(t2)));
        assertTrue(diff.contains("leftMsg"));
        assertTrue(diff.contains("rightMsg"));
    }

    @Test
    public void testDiffWhenAllEqualIsEmpty() {
        SimpleStatus s1 = new SimpleStatus(Status.INFO, "same", null, 12345L);
        SimpleStatus s2 = new SimpleStatus(Status.INFO, "same", null, 12345L);
        assertEquals("", StatusUtil.diff(s1, s2));
    }
}
