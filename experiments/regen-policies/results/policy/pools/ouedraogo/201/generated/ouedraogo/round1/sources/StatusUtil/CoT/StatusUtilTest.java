package ch.qos.logback.core.status;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import ch.qos.logback.core.spi.LifeCycle;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.regex.PatternSyntaxException;

import static org.junit.Assert.*;

public class StatusUtilTest {

    /* --------------------------------------------------------------------- */
    /* Helper stub implementations                                            */
    /* --------------------------------------------------------------------- */

    /** Minimal {@link Status} implementation used only for testing. */
    private static class SimpleStatus implements Status {
        private final int level;
        private final long timestamp;
        private final String message;
        private final Throwable throwable;
        private final Object origin;

        SimpleStatus(int level, long timestamp, String message) {
            this(level, timestamp, message, null, null);
        }

        SimpleStatus(int level, long timestamp, String message, Throwable throwable) {
            this(level, timestamp, message, throwable, null);
        }

        SimpleStatus(int level, long timestamp, String message, Throwable throwable, Object origin) {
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

        // Unused methods – provide simple defaults
        @Override public int INFO() { return INFO; }
        @Override public int WARN() { return WARN; }
        @Override public int ERROR() { return ERROR; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public java.util.Iterator<Status> iterator() { return Collections.emptyIterator(); }
        @Override public java.util.Date getDate() { return null; }
    }

    /** Minimal {@link StatusManager} implementation used only for testing. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listenerList = new ArrayList<>();

        @Override public void add(Status status) { statusList.add(status); }

        @Override public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override public int getCount() { return statusList.size(); }

        @Override public boolean add(StatusListener listener) {
            return listenerList.add(listener);
        }

        @Override public void remove(StatusListener listener) {
            listenerList.remove(listener);
        }

        @Override public void clear() {
            statusList.clear();
            listenerList.clear();
        }

        @Override public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listenerList);
        }
    }

    /** Minimal {@link Context} implementation used only for testing. */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager;

        SimpleContext(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override public StatusManager getStatusManager() {
            return statusManager;
        }

        // The remaining Context methods are not needed for the tests.
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return null; }
        @Override public String getName() { return null; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return 0L; }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return null; }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public ch.qos.logback.core.spi.SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(ch.qos.logback.core.spi.SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    /** Dummy {@link StatusListener} – the real interface only requires the
     *  {@code addStatusEvent} method plus LifeCycle methods. */
    private static class DummyStatusListener implements StatusListener {
        @Override public void addStatusEvent(Status status) {}
        @Override public void start() {}
        @Override public void stop() {}
        @Override public boolean isStarted() { return false; }
    }

    /* --------------------------------------------------------------------- */
    /* 1.  Public method signatures (extracted for documentation)           */
    /* --------------------------------------------------------------------- */
    // Constructors
    //   public StatusUtil(StatusManager sm)
    //   public StatusUtil(Context context)

    // Static methods
    //   public static boolean contextHasStatusListener(Context context)
    //   public static List<Status> filterStatusListByTimeThreshold(List<Status> rawList, long threshold)
    //   public static String diff(Status left, Status right)

    // Instance methods
    //   public void addStatus(Status status)
    //   public void addInfo(Object caller, String msg)
    //   public void addWarn(Object caller, String msg)
    //   public void addError(Object caller, String msg, Throwable t)
    //   public boolean hasXMLParsingErrors(long threshold)
    //   public boolean noXMLParsingErrorsOccurred(long threshold)
    //   public int getHighestLevel(long threshold)
    //   public boolean isErrorFree(long threshold)
    //   public boolean isWarningOrErrorFree(long threshold)
    //   public boolean containsMatch(long threshold, int level, String regex)
    //   public boolean containsMatch(int level, String regex)
    //   public boolean containsMatch(String regex)
    //   public int levelCount(int level, long threshold)
    //   public int matchCount(String regex)
    //   public boolean containsException(Class<?> exceptionType)
    //   public boolean containsException(Class<?> exceptionType, String msgRegex)
    //   public long timeOfLastReset()

    /* --------------------------------------------------------------------- */
    /* 2.  Basic test cases for each public method                           */
    /* --------------------------------------------------------------------- */

    @Test
    public void testContextHasStatusListener_nullStatusManager_returnsFalse() {
        Context ctx = new SimpleContext(null);
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_emptyListenerList_returnsFalse() {
        SimpleStatusManager sm = new SimpleStatusManager(); // no listeners added
        Context ctx = new SimpleContext(sm);
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_nonEmptyListenerList_returnsTrue() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new DummyStatusListener());
        Context ctx = new SimpleContext(sm);
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testFilterStatusListByTimeThreshold_emptyList_returnsEmpty() {
        List<Status> raw = Collections.emptyList();
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, 1000L);
        assertTrue(filtered.isEmpty());
    }

    @Test
    public void testFilterStatusListByTimeThreshold_filtersCorrectly() {
        long now = System.currentTimeMillis();
        List<Status> raw = new ArrayList<>();
        raw.add(new SimpleStatus(Status.INFO, now - 2000, "old"));
        raw.add(new SimpleStatus(Status.INFO, now, "new"));
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, now - 1000);
        assertEquals(1, filtered.size());
        assertEquals("new", filtered.get(0).getMessage());
    }

    @Test
    public void testAddStatus_nullStatusManager_doesNotThrow() {
        StatusUtil util = new StatusUtil((StatusManager) null);
        // should simply return without NPE
        util.addStatus(new SimpleStatus(Status.INFO, System.currentTimeMillis(), "msg"));
    }

    @Test
    public void testAddInfoAddsStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "info-message");
        assertEquals(1, sm.getCopyOfStatusList().size());
        assertEquals("info-message", sm.getCopyOfStatusList().get(0).getMessage());
    }

    @Test
    public void testAddWarnAddsStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addWarn(this, "warn-message");
        assertEquals(1, sm.getCopyOfStatusList().size());
        assertEquals("warn-message", sm.getCopyOfStatusList().get(0).getMessage());
    }

    @Test
    public void testAddErrorAddsStatus() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        Throwable t = new RuntimeException("boom");
        util.addError(this, "error-message", t);
        assertEquals(1, sm.getCopyOfStatusList().size());
        assertEquals("error-message", sm.getCopyOfStatusList().get(0).getMessage());
        assertEquals(t, sm.getCopyOfStatusList().get(0).getThrowable());
    }

    @Test
    public void testHasXMLParsingErrors_trueWhenErrorStatusMatches() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.ERROR, System.currentTimeMillis(),
                CoreConstants.XML_PARSING));
        assertTrue(util.hasXMLParsingErrors(0));
    }

    @Test
    public void testHasXMLParsingErrors_falseWhenNoMatch() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        sm.add(new SimpleStatus(Status.ERROR, System.currentTimeMillis(),
                "some other error"));
        assertFalse(util.hasXMLParsingErrors(0));
    }

    @Test
    public void testNoXMLParsingErrorsOccurred_isNegation() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.noXMLParsingErrorsOccurred(0));
        sm.add(new SimpleStatus(Status.ERROR, System.currentTimeMillis(),
                CoreConstants.XML_PARSING));
        assertFalse(util.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void testGetHighestLevel_returnsMaximumLevel() {
        SimpleStatusManager sm = new SimpleStatusManager();
        long now = System.currentTimeMillis();
        sm.add(new SimpleStatus(Status.INFO, now, "info"));
        sm.add(new SimpleStatus(Status.WARN, now, "warn"));
        sm.add(new SimpleStatus(Status.ERROR, now, "error"));
        StatusUtil util = new StatusUtil(sm);
        assertEquals(Status.ERROR, util.getHighestLevel(0));
    }

    @Test
    public void testIsErrorFree_trueWhenNoError() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.WARN, System.currentTimeMillis(), "warn"));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.isErrorFree(0));
    }

    @Test
    public void testIsErrorFree_falseWhenErrorPresent() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.ERROR, System.currentTimeMillis(), "error"));
        StatusUtil util = new StatusUtil(sm);
        assertFalse(util.isErrorFree(0));
    }

    @Test
    public void testIsWarningOrErrorFree_trueWhenOnlyInfo() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, System.currentTimeMillis(), "info"));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.isWarningOrErrorFree(0));
    }

    @Test
    public void testIsWarningOrErrorFree_falseWhenWarnOrError() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.WARN, System.currentTimeMillis(), "warn"));
        StatusUtil util = new StatusUtil(sm);
        assertFalse(util.isWarningOrErrorFree(0));
    }

    @Test
    public void testContainsMatch_withThresholdAndLevel() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.WARN, 5000L, "abc123"));
        sm.add(new SimpleStatus(Status.WARN, 1000L, "def456"));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.containsMatch(4000L, Status.WARN, "abc\\d+"));
        assertFalse(util.containsMatch(6000L, Status.WARN, "abc\\d+"));
    }

    @Test
    public void testContainsMatch_overloadedLevelOnly() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.WARN, 0L, "xyz789"));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.containsMatch(Status.WARN, "xyz\\d+"));
    }

    @Test
    public void testContainsMatch_regexOnly() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, 0L, "prefix-suffix"));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.containsMatch("prefix-.*"));
    }

    @Test(expected = PatternSyntaxException.class)
    public void testContainsMatch_invalidRegex_throwsException() {
        SimpleStatusManager sm = new SimpleStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.containsMatch(0L, Status.INFO, "*invalid[");
    }

    @Test
    public void testLevelCount_countsCorrectly() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.WARN, 0L, "w1"));
        sm.add(new SimpleStatus(Status.WARN, 0L, "w2"));
        sm.add(new SimpleStatus(Status.INFO, 0L, "i1"));
        StatusUtil util = new StatusUtil(sm);
        assertEquals(2, util.levelCount(Status.WARN, 0));
        assertEquals(1, util.levelCount(Status.INFO, 0));
    }

    @Test
    public void testMatchCount_countsMatchingMessages() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, 0L, "alpha"));
        sm.add(new SimpleStatus(Status.INFO, 0L, "beta"));
        sm.add(new SimpleStatus(Status.INFO, 0L, "alphabet"));
        StatusUtil util = new StatusUtil(sm);
        assertEquals(2, util.matchCount("alpha.*"));
    }

    @Test
    public void testContainsException_detectsExceptionType() {
        SimpleStatusManager sm = new SimpleStatusManager();
        Throwable cause = new IllegalArgumentException("bad arg");
        Throwable top = new RuntimeException("wrapper", cause);
        sm.add(new SimpleStatus(Status.ERROR, 0L, "exception", top));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.containsException(IllegalArgumentException.class));
    }

    @Test
    public void testContainsException_withMessageRegex() {
        SimpleStatusManager sm = new SimpleStatusManager();
        Throwable ex = new IllegalStateException("State is invalid");
        sm.add(new SimpleStatus(Status.ERROR, 0L, "exception", ex));
        StatusUtil util = new StatusUtil(sm);
        assertTrue(util.containsException(IllegalStateException.class, "State is.*"));
        assertFalse(util.containsException(IllegalStateException.class, "Other.*"));
    }

    @Test
    public void testTimeOfLastReset_returnsMinusOneWhenNoReset() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, 1000L, "some msg"));
        StatusUtil util = new StatusUtil(sm);
        assertEquals(-1L, util.timeOfLastReset());
    }

    @Test
    public void testTimeOfLastReset_findsLatestResetMessage() {
        SimpleStatusManager sm = new SimpleStatusManager();
        sm.add(new SimpleStatus(Status.INFO, 1000L, CoreConstants.RESET_MSG_PREFIX));
        sm.add(new SimpleStatus(Status.INFO, 2000L, "other"));
        sm.add(new SimpleStatus(Status.INFO, 3000L, CoreConstants.RESET_MSG_PREFIX));
        StatusUtil util = new StatusUtil(sm);
        assertEquals(3000L, util.timeOfLastReset());
    }

    @Test
    public void testDiff_allFieldsEqual_returnsEmptyString() {
        Status left = new SimpleStatus(Status.WARN, 12345L, "same");
        Status right = new SimpleStatus(Status.WARN, 12345L, "same");
        assertEquals("", StatusUtil.diff(left, right));
    }

    @Test
    public void testDiff_detectsDifferences() {
        Status left = new SimpleStatus(Status.INFO, 1000L, "left");
        Status right = new SimpleStatus(Status.ERROR, 2000L, "right");
        String diff = StatusUtil.diff(left, right);
        // Order of appends is level, timestamp, message
        assertTrue(diff.contains("left.level"));
        assertTrue(diff.contains("left.timestamp"));
        assertTrue(diff.contains("left.message"));
        assertTrue(diff.contains("right.level"));
        assertTrue(diff.contains("right.timestamp"));
        assertTrue(diff.contains("right.message"));
    }

    /* --------------------------------------------------------------------- */
    /* 3.  Edge‑case specific tests (already covered above)                  */
    /* --------------------------------------------------------------------- */
    // - null StatusManager handling (addStatus)
    // - empty collections (filter, listener list)
    // - invalid regex (PatternSyntaxException)
    // - no reset message (-1)
    // - multiple reset messages (last one wins)
    // - exception chain traversal
    // - diff with multiple differing fields

}
