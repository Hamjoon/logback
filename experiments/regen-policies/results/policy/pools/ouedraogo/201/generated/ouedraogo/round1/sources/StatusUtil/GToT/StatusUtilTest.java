package ch.qos.logback.core.status;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Before;
import org.junit.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class StatusUtilTest {

    /** -----------------------------------------------------------------------
     *  Minimal test doubles for the Logback interfaces
     *  --------------------------------------------------------------------- */
    private static class TestStatus implements Status {
        static final int INFO = 0;
        static final int WARN = 1;
        static final int ERROR = 2;

        private final int level;
        private final String message;
        private final long timestamp;
        private final Throwable throwable;

        TestStatus(int level, String message) {
            this(level, message, System.currentTimeMillis(), null);
        }

        TestStatus(int level, String message, long timestamp, Throwable throwable) {
            this.level = level;
            this.message = message;
            this.timestamp = timestamp;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }
        @Override public int getEffectiveLevel() { return level; }
        @Override public Object getOrigin() { return null; }
        @Override public String getMessage() { return message; }
        @Override public Throwable getThrowable() { return throwable; }
        @Override public long getTimestamp() { return timestamp; }
        @Override public boolean hasChildren() { return false; }
        @Override public void add(Status child) {}
        @Override public boolean remove(Status child) { return false; }
        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }

        // the remaining default methods are not needed for the tests
    }

    private static class TestStatusManager implements StatusManager {
        private final List<Status> statuses = new ArrayList<>();
        private final List<StatusListener> listeners = new ArrayList<>();

        @Override public void add(Status status) { if (status != null) statuses.add(status); }
        @Override public List<Status> getCopyOfStatusList() { return new ArrayList<>(statuses); }
        @Override public int getCount() { return statuses.size(); }
        @Override public boolean add(StatusListener listener) { return listeners.add(listener); }
        @Override public void remove(StatusListener listener) { listeners.remove(listener); }
        @Override public void clear() { statuses.clear(); }
        @Override public List<StatusListener> getCopyOfStatusListenerList() { return new ArrayList<>(listeners); }
    }

    private static class TestContext implements Context {
        private final TestStatusManager sm = new TestStatusManager();

        @Override public StatusManager getStatusManager() { return sm; }

        // --------------------------------------------------------------------
        // The remaining Context methods are not used in the tests; they are
        // implemented as no‑ops or simple stubs.
        // --------------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) {}
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) {}
        @Override public java.util.Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) {}
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public java.util.concurrent.locks.ReentrantLock getConfigurationLock() { return new java.util.concurrent.locks.ReentrantLock(); }
        @Override public java.util.concurrent.ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getExecutorService() { return null; }
        @Override public java.util.concurrent.ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) {}
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) {}
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) {}
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void removeConfigurationEventListener(ConfigurationEventListener listener) {}
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) {}
    }

    private TestContext context;
    private StatusUtil util;

    @Before
    public void setUp() {
        context = new TestContext();
        util = new StatusUtil(context);
    }

    /** -----------------------------------------------------------------------
     *  1.  contextHasStatusListener
     *  --------------------------------------------------------------------- */
    @Test
    public void testContextHasStatusListener_whenListenersPresent_returnsTrue() {
        StatusListener dummy = new StatusListener() {};
        context.getStatusManager().add(dummy);
        assertTrue(StatusUtil.contextHasStatusListener(context));
    }

    @Test
    public void testContextHasStatusListener_whenNoListeners_returnsFalse() {
        assertFalse(StatusUtil.contextHasStatusListener(context));
    }

    /** -----------------------------------------------------------------------
     *  2.  filterStatusListByTimeThreshold
     *  --------------------------------------------------------------------- */
    @Test
    public void testFilterStatusListByTimeThreshold_filtersCorrectly() {
        long now = System.currentTimeMillis();
        List<Status> raw = new ArrayList<>();
        raw.add(new TestStatus(TestStatus.INFO, "old", now - 1000, null));
        raw.add(new TestStatus(TestStatus.WARN, "new", now + 10, null));

        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, now);
        assertEquals(1, filtered.size());
        assertEquals("new", filtered.get(0).getMessage());
    }

    @Test
    public void testFilterStatusListByTimeThreshold_withEmptyList_returnsEmpty() {
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(Collections.emptyList(), 0);
        assertTrue(filtered.isEmpty());
    }

    /** -----------------------------------------------------------------------
     *  3.  addInfo / addWarn / addError
     *  --------------------------------------------------------------------- */
    @Test
    public void testAddInfoAddsStatusWithCorrectMessage() {
        util.addInfo(this, "info message");
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        assertEquals("info message", list.get(0).getMessage());
    }

    @Test
    public void testAddWarnAddsStatusWithCorrectMessage() {
        util.addWarn(this, "warn message");
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        assertEquals("warn message", list.get(0).getMessage());
    }

    @Test
    public void testAddErrorAddsStatusWithMessageAndThrowable() {
        Throwable t = new IllegalArgumentException("bad arg");
        util.addError(this, "error message", t);
        List<Status> list = context.getStatusManager().getCopyOfStatusList();
        assertEquals(1, list.size());
        assertEquals("error message", list.get(0).getMessage());
        assertSame(t, list.get(0).getThrowable());
    }

    /** -----------------------------------------------------------------------
     *  4.  hasXMLParsingErrors / noXMLParsingErrorsOccurred
     *  --------------------------------------------------------------------- */
    @Test
    public void testHasXMLParsingErrors_detectsErrorStatus() {
        // add an ERROR status whose message contains the XML parsing constant
        util.addError(this, CoreConstants.XML_PARSING, new RuntimeException("boom"));
        assertTrue(util.hasXMLParsingErrors(0));
        assertFalse(util.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void testHasXMLParsingErrors_returnsFalseWhenNoMatchingError() {
        util.addInfo(this, "some info");
        assertFalse(util.hasXMLParsingErrors(0));
    }

    /** -----------------------------------------------------------------------
     *  5.  getHighestLevel
     *  --------------------------------------------------------------------- */
    @Test
    public void testGetHighestLevel_returnsMaxLevelWithinThreshold() {
        long now = System.currentTimeMillis();
        util.addInfo(this, "info");
        util.addWarn(this, "warn");
        util.addError(this, "error", new RuntimeException());

        // set a threshold that excludes the error (timestamp is now, so we use now+1)
        int level = util.getHighestLevel(now + 1);
        assertEquals(TestStatus.WARN, level);
    }

    /** -----------------------------------------------------------------------
     *  6.  isErrorFree / isWarningOrErrorFree
     *  --------------------------------------------------------------------- */
    @Test
    public void testIsErrorFree_and_isWarningOrErrorFree() {
        util.addInfo(this, "info");
        assertTrue(util.isErrorFree(0));
        assertTrue(util.isWarningOrErrorFree(0));

        util.addError(this, "error", new RuntimeException());
        assertFalse(util.isErrorFree(0));
        assertFalse(util.isWarningOrErrorFree(0));
    }

    /** -----------------------------------------------------------------------
     *  7.  containsMatch (all overloads)
     *  --------------------------------------------------------------------- */
    @Test
    public void testContainsMatch_withThresholdLevelAndRegex() {
        util.addInfo(this, "startsWithFoo");
        util.addWarn(this, "Bar");

        assertTrue(util.containsMatch(0, TestStatus.INFO, "^starts"));
        assertFalse(util.containsMatch(0, TestStatus.WARN, "^starts"));
    }

    @Test
    public void testContainsMatch_overloadLevelAndRegex() {
        util.addInfo(this, "alpha");
        assertTrue(util.containsMatch(TestStatus.INFO, "^a"));
        assertFalse(util.containsMatch(TestStatus.WARN, "^a"));
    }

    @Test
    public void testContainsMatch_overloadRegexOnly() {
        util.addInfo(this, "beta");
        assertTrue(util.containsMatch("^b"));
        assertFalse(util.containsMatch("^c"));
    }

    /** -----------------------------------------------------------------------
     *  8.  levelCount
     *  --------------------------------------------------------------------- */
    @Test
    public void testLevelCount_countsCorrectlyWithinThreshold() {
        util.addInfo(this, "i1");
        util.addInfo(this, "i2");
        util.addWarn(this, "w1");
        long now = System.currentTimeMillis();
        assertEquals(2, util.levelCount(TestStatus.INFO, now));
        assertEquals(1, util.levelCount(TestStatus.WARN, now));
    }

    /** -----------------------------------------------------------------------
     *  9.  matchCount
     *  --------------------------------------------------------------------- */
    @Test
    public void testMatchCount_countsAllMatchingMessages() {
        util.addInfo(this, "apple");
        util.addInfo(this, "apricot");
        util.addInfo(this, "banana");
        assertEquals(2, util.matchCount("^a"));
        assertEquals(0, util.matchCount("^z"));
    }

    /** -----------------------------------------------------------------------
     * 10.  containsException (with and without message regex)
     *  --------------------------------------------------------------------- */
    @Test
    public void testContainsException_detectsExceptionType() {
        RuntimeException root = new RuntimeException("root");
        IllegalArgumentException iae = new IllegalArgumentException("bad", root);
        util.addError(this, "exception test", iae);

        assertTrue(util.containsException(IllegalArgumentException.class));
        assertTrue(util.containsException(RuntimeException.class));
        assertFalse(util.containsException(NullPointerException.class));
    }

    @Test
    public void testContainsException_withMessageRegex() {
        IllegalArgumentException iae = new IllegalArgumentException("specific message");
        util.addError(this, "msg", iae);

        assertTrue(util.containsException(IllegalArgumentException.class, "^specific"));
        assertFalse(util.containsException(IllegalArgumentException.class, "^other"));
    }

    /** -----------------------------------------------------------------------
     * 11.  timeOfLastReset
     *  --------------------------------------------------------------------- */
    @Test
    public void testTimeOfLastReset_findsTimestampWhenResetMessagePresent() throws InterruptedException {
        // add a normal status, then a reset status, then another normal status
        util.addInfo(this, "first");
        Thread.sleep(5);
        long resetTime = System.currentTimeMillis();
        util.addInfo(this, CoreConstants.RESET_MSG_PREFIX);
        Thread.sleep(5);
        util.addInfo(this, "after");

        long found = util.timeOfLastReset();
        assertEquals(resetTime, found);
    }

    @Test
    public void testTimeOfLastReset_returnsMinusOneWhenAbsent() {
        util.addInfo(this, "nothing");
        assertEquals(-1, util.timeOfLastReset());
    }

    /** -----------------------------------------------------------------------
     * 12.  diff
     *  --------------------------------------------------------------------- */
    @Test
    public void testDiff_reportsAllDifferences() {
        Status left = new TestStatus(TestStatus.INFO, "msg1", 1000L, null);
        Status right = new TestStatus(TestStatus.WARN, "msg2", 2000L, null);
        String result = StatusUtil.diff(left, right);

        assertTrue(result.contains("left.level"));
        assertTrue(result.contains("left.timestamp"));
        assertTrue(result.contains("left.message"));
    }

    @Test
    public void testDiff_returnsEmptyWhenStatusesAreEqual() {
        Status s1 = new TestStatus(TestStatus.INFO, "same", 1234L, null);
        Status s2 = new TestStatus(TestStatus.INFO, "same", 1234L, null);
        assertEquals("", StatusUtil.diff(s1, s2));
    }

    /** -----------------------------------------------------------------------
     *  Edge‑case tests for null / empty inputs and illegal arguments
     *  --------------------------------------------------------------------- */
    @Test(expected = NullPointerException.class)
    public void testContainsMatch_regexNull_throwsNPE() {
        util.containsMatch(0, TestStatus.INFO, null);
    }

    @Test(expected = NullPointerException.class)
    public void testContainsMatch_regexNull_overload_throwsNPE() {
        util.containsMatch(null);
    }

    @Test
    public void testFilterStatusListByTimeThreshold_withNegativeThreshold() {
        long now = System.currentTimeMillis();
        List<Status> raw = new ArrayList<>();
        raw.add(new TestStatus(TestStatus.INFO, "old", now - 100, null));
        raw.add(new TestStatus(TestStatus.INFO, "new", now + 100, null));

        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, -1);
        assertEquals(2, filtered.size()); // negative threshold includes everything
    }

    @Test
    public void testLevelCount_withNoStatusesReturnsZero() {
        assertEquals(0, util.levelCount(TestStatus.ERROR, 0));
    }
}
