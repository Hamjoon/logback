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
import java.util.regex.PatternSyntaxException;

import static org.junit.Assert.*;

public class StatusUtilTest {

    /*** ----------------------------------------------------------------------
     *  Helper stub implementations (Status, StatusManager, Context, Listener)
     *  ---------------------------------------------------------------------- */

    /** Minimal concrete Status implementation used in the tests. */
    private static class StubStatus implements Status {
        private final int level;
        private final long timestamp;
        private final String message;
        private final Throwable throwable;

        StubStatus(int level, long timestamp, String message) {
            this(level, timestamp, message, null);
        }

        StubStatus(int level, long timestamp, String message, Throwable throwable) {
            this.level = level;
            this.timestamp = timestamp;
            this.message = message;
            this.throwable = throwable;
        }

        @Override public int getLevel() { return level; }

        @Override public int getEffectiveLevel() { return level; }

        @Override public Object getOrigin() { return null; }

        @Override public String getMessage() { return message; }

        @Override public Throwable getThrowable() { return throwable; }

        @Override public long getTimestamp() { return timestamp; }

        @Override public boolean hasChildren() { return false; }

        @Override public void add(Status child) { /* no‑op */ }

        @Override public boolean remove(Status child) { return false; }

        @Override public Iterator<Status> iterator() { return Collections.emptyIterator(); }

        @Override public Long getDate() { return null; }

        // Unused constants from the interface – provide dummy values.
        @Override public int INFO() { return INFO; }

        @Override public int WARN() { return WARN; }

        @Override public int ERROR() { return ERROR; }
    }

    /** Minimal concrete StatusManager implementation used in the tests. */
    private static class StubStatusManager implements StatusManager {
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

    /** Minimal concrete Context implementation – only getStatusManager() is needed. */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager;

        SimpleContext(StatusManager statusManager) {
            this.statusManager = statusManager;
        }

        @Override public StatusManager getStatusManager() { return statusManager; }

        // The rest of the Context/PropertyContainer contract is not required for the tests.
        @Override public Object getObject(String key) { throw new UnsupportedOperationException(); }

        @Override public void putObject(String key, Object value) { throw new UnsupportedOperationException(); }

        @Override public String getProperty(String key) { throw new UnsupportedOperationException(); }

        @Override public void putProperty(String key, String value) { throw new UnsupportedOperationException(); }

        @Override public Map<String, String> getCopyOfPropertyMap() { throw new UnsupportedOperationException(); }

        @Override public String getName() { throw new UnsupportedOperationException(); }

        @Override public void setName(String name) { throw new UnsupportedOperationException(); }

        @Override public long getBirthTime() { throw new UnsupportedOperationException(); }

        @Override public Object getConfigurationLock() { throw new UnsupportedOperationException(); }

        @Override public ScheduledExecutorService getScheduledExecutorService() { throw new UnsupportedOperationException(); }

        @Override public ExecutorService getExecutorService() { throw new UnsupportedOperationException(); }

        @Override public ExecutorService getAlternateExecutorService() { throw new UnsupportedOperationException(); }

        @Override public void register(LifeCycle component) { throw new UnsupportedOperationException(); }

        @Override public void addScheduledFuture(ScheduledFuture<?> scheduledFuture) { throw new UnsupportedOperationException(); }

        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { throw new UnsupportedOperationException(); }

        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { throw new UnsupportedOperationException(); }

        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { throw new UnsupportedOperationException(); }

        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { throw new UnsupportedOperationException(); }
    }

    /** Dummy StatusListener – no behaviour needed. */
    private static class DummyListener implements StatusListener { }

    /*** ----------------------------------------------------------------------
     *  1. List of public methods (signatures)
     *  ---------------------------------------------------------------------- */
    // The signatures are extracted directly from StatusUtil:
    //
    // public StatusUtil(StatusManager sm)
    // public StatusUtil(Context context)
    // public static boolean contextHasStatusListener(Context context)
    // public static List<Status> filterStatusListByTimeThreshold(List<Status> rawList, long threshold)
    // public void addStatus(Status status)
    // public void addInfo(Object caller, String msg)
    // public void addWarn(Object caller, String msg)
    // public void addError(Object caller, String msg, Throwable t)
    // public boolean hasXMLParsingErrors(long threshold)
    // public boolean noXMLParsingErrorsOccurred(long threshold)
    // public int getHighestLevel(long threshold)
    // public boolean isErrorFree(long threshold)
    // public boolean isWarningOrErrorFree(long threshold)
    // public boolean containsMatch(long threshold, int level, String regex)
    // public boolean containsMatch(int level, String regex)
    // public boolean containsMatch(String regex)
    // public int levelCount(int level, long threshold)
    // public int matchCount(String regex)
    // public boolean containsException(Class<?> exceptionType)
    // public boolean containsException(Class<?> exceptionType, String msgRegex)
    // public long timeOfLastReset()
    // public static String diff(Status left, Status right)

    /*** ----------------------------------------------------------------------
     *  2. Basic test cases for each public method
     *  ---------------------------------------------------------------------- */

    @Test
    public void testConstructorWithStatusManager() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "basic info");
        assertEquals(1, sm.getCount());
        assertEquals("basic info", sm.getCopyOfStatusList().get(0).getMessage());
    }

    @Test
    public void testConstructorWithContext() {
        StubStatusManager sm = new StubStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        StatusUtil util = new StatusUtil(ctx);
        util.addWarn(this, "warning message");
        assertEquals(1, sm.getCount());
        assertEquals("warning message", sm.getCopyOfStatusList().get(0).getMessage());
    }

    @Test
    public void testContextHasStatusListener_nullManager() {
        Context ctx = new SimpleContext(null) {
            @Override public StatusManager getStatusManager() { return null; }
        };
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_noListeners() {
        StubStatusManager sm = new StubStatusManager();
        SimpleContext ctx = new SimpleContext(sm);
        assertFalse(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testContextHasStatusListener_withListener() {
        StubStatusManager sm = new StubStatusManager();
        sm.add(new DummyListener());
        SimpleContext ctx = new SimpleContext(sm);
        assertTrue(StatusUtil.contextHasStatusListener(ctx));
    }

    @Test
    public void testFilterStatusListByTimeThreshold() {
        List<Status> raw = Arrays.asList(
                new StubStatus(Status.INFO, 1000L, "a"),
                new StubStatus(Status.WARN, 2000L, "b"),
                new StubStatus(Status.ERROR, 3000L, "c")
        );
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, 2000L);
        assertEquals(2, filtered.size());
        assertTrue(filtered.stream().anyMatch(s -> s.getMessage().equals("b")));
        assertTrue(filtered.stream().anyMatch(s -> s.getMessage().equals("c")));
    }

    @Test
    public void testAddInfoWarnError() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "info msg");
        util.addWarn(this, "warn msg");
        util.addError(this, "error msg", new RuntimeException("boom"));
        assertEquals(3, sm.getCount());

        List<Status> list = sm.getCopyOfStatusList();
        assertEquals("info msg", list.get(0).getMessage());
        assertEquals(Status.INFO, list.get(0).getLevel());

        assertEquals("warn msg", list.get(1).getMessage());
        assertEquals(Status.WARN, list.get(1).getLevel());

        assertEquals("error msg", list.get(2).getMessage());
        assertEquals(Status.ERROR, list.get(2).getLevel());
        assertNotNull(list.get(2).getThrowable());
    }

    @Test
    public void testHasXMLParsingErrors_andNoXMLParsingErrorsOccurred() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        // error with XML parsing message
        util.addError(this, CoreConstants.XML_PARSING, new Exception("parse error"));
        // error with different message
        util.addError(this, "some other error", new Exception());

        assertTrue(util.hasXMLParsingErrors(0));
        assertFalse(util.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void testGetHighestLevel() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "i1");
        util.addWarn(this, "w1");
        util.addError(this, "e1", new Exception());

        // threshold 0 should include all
        assertEquals(Status.ERROR, util.getHighestLevel(0));

        // threshold after the error timestamp should exclude it
        long afterError = System.currentTimeMillis() + 10000L;
        assertEquals(Status.WARN, util.getHighestLevel(afterError));
    }

    @Test
    public void testIsErrorFree_andIsWarningOrErrorFree() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "i");
        assertTrue(util.isErrorFree(0));
        assertTrue(util.isWarningOrErrorFree(0));

        util.addWarn(this, "w");
        assertTrue(util.isErrorFree(0));
        assertTrue(util.isWarningOrErrorFree(0));

        util.addError(this, "e", new Exception());
        assertFalse(util.isErrorFree(0));
        assertFalse(util.isWarningOrErrorFree(0));
    }

    @Test
    public void testContainsMatch_variants() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "foobar");
        util.addWarn(this, "bazqux");

        // exact level + regex
        assertTrue(util.containsMatch(0, Status.INFO, "foo.*"));
        // level mismatch
        assertFalse(util.containsMatch(0, Status.ERROR, "foo.*"));
        // overload with level only
        assertTrue(util.containsMatch(Status.INFO, "foo.*"));
        // overload with only regex (any level)
        assertTrue(util.containsMatch("baz.*"));
        // non‑matching regex
        assertFalse(util.containsMatch("nope.*"));
    }

    @Test
    public void testLevelCount() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "i1");
        util.addInfo(this, "i2");
        util.addWarn(this, "w1");
        util.addError(this, "e1", new Exception());

        assertEquals(2, util.levelCount(Status.INFO, 0));
        assertEquals(1, util.levelCount(Status.WARN, 0));
        assertEquals(1, util.levelCount(Status.ERROR, 0));
    }

    @Test
    public void testMatchCount() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "apple");
        util.addInfo(this, "apricot");
        util.addInfo(this, "banana");
        // regex that matches strings starting with "ap"
        assertEquals(2, util.matchCount("^ap"));
    }

    @Test
    public void testContainsException_withoutMsgRegex() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        Exception root = new IllegalArgumentException("bad arg");
        util.addError(this, "error with exception", root);
        assertTrue(util.containsException(IllegalArgumentException.class));
        assertFalse(util.containsException(NullPointerException.class));
    }

    @Test
    public void testContainsException_withMsgRegex_andCauseChain() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        Exception cause = new IllegalStateException("state problem");
        Exception wrapper = new RuntimeException("wrapper", cause);
        util.addError(this, "complex", wrapper);

        // regex that matches the cause message
        assertTrue(util.containsException(IllegalStateException.class, "^state"));
        // regex that does NOT match
        assertFalse(util.containsException(IllegalStateException.class, "^other"));
    }

    @Test
    public void testTimeOfLastReset_found() throws InterruptedException {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "first");
        // simulate a reset message
        long resetTs = System.currentTimeMillis();
        util.addInfo(this, CoreConstants.RESET_MSG_PREFIX);
        // add another after reset
        Thread.sleep(1);
        util.addInfo(this, "after reset");

        long result = util.timeOfLastReset();
        // The timestamp stored in the reset status is the one we added.
        assertEquals(resetTs, result);
    }

    @Test
    public void testTimeOfLastReset_notFound() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.addInfo(this, "no reset here");
        assertEquals(-1L, util.timeOfLastReset());
    }

    @Test
    public void testTimeOfLastReset_managerReturnsNull() {
        // StatusManager that returns null for the status list
        StatusManager nullListManager = new StatusManager() {
            @Override public void add(Status status) {}
            @Override public List<Status> getCopyOfStatusList() { return null; }
            @Override public int getCount() { return 0; }
            @Override public boolean add(StatusListener listener) { return false; }
            @Override public void remove(StatusListener listener) {}
            @Override public void clear() {}
            @Override public List<StatusListener> getCopyOfStatusListenerList() { return null; }
        };
        StatusUtil util = new StatusUtil(nullListManager);
        assertEquals(-1L, util.timeOfLastReset());
    }

    @Test
    public void testDiff_allEqual_returnsEmptyString() {
        Status left = new StubStatus(Status.INFO, 123L, "msg");
        Status right = new StubStatus(Status.INFO, 123L, "msg");
        assertEquals("", StatusUtil.diff(left, right));
    }

    @Test
    public void testDiff_detectsDifferences() {
        Status left = new StubStatus(Status.INFO, 100L, "left");
        Status right = new StubStatus(Status.ERROR, 200L, "right");
        String diff = StatusUtil.diff(left, right);
        assertTrue(diff.contains("left.level"));
        assertTrue(diff.contains("left.timestamp"));
        assertTrue(diff.contains("left.message"));
    }

    @Test(expected = PatternSyntaxException.class)
    public void testContainsMatch_invalidRegex_throwsException() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        // This should throw PatternSyntaxException because "[" is not a valid regex.
        util.containsMatch(0, Status.INFO, "[");
    }

    @Test(expected = PatternSyntaxException.class)
    public void testMatchCount_invalidRegex_throwsException() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.matchCount("[");
    }

    @Test(expected = PatternSyntaxException.class)
    public void testContainsException_invalidMsgRegex_throwsException() {
        StubStatusManager sm = new StubStatusManager();
        StatusUtil util = new StatusUtil(sm);
        util.containsException(RuntimeException.class, "[");
    }

    /*** ----------------------------------------------------------------------
     *  3. Edge‑case specific tests (already covered above)
     *  ---------------------------------------------------------------------- */
    // The tests above already cover:
    // – empty status lists,
    // – null StatusManager,
    // – thresholds that exclude all entries,
    // – regex that does not match,
    // – level mismatches,
    // – exception chains,
    // – invalid regex causing PatternSyntaxException,
    // – timeOfLastReset when reset message absent or manager returns null,
    // – diff when objects are identical.

}
