package ch.qos.logback.core.status;
import ch.qos.logback.core.spi.ConfigurationEvent;
import ch.qos.logback.core.spi.ConfigurationEventListener;
import ch.qos.logback.core.spi.LifeCycle;
import ch.qos.logback.core.spi.SequenceNumberGenerator;


import ch.qos.logback.core.Context;
import ch.qos.logback.core.CoreConstants;
import org.junit.Before;
import org.junit.Test;

import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.ScheduledExecutorService;

import static org.junit.Assert.*;

/**
 * Comprehensive JUnit‑4 test suite for {@link StatusUtil}.
 *
 * The tests use simple in‑memory stub implementations of {@link StatusManager},
 * {@link Context} and {@link StatusListener}.  No external Logback classes are
 * mocked; the real concrete {@code *Status} classes (InfoStatus, WarnStatus,
 * ErrorStatus) are instantiated directly.
 */
public class StatusUtilTest {

    /** Minimal {@link StatusManager} implementation that stores statuses in a list. */
    private static class SimpleStatusManager implements StatusManager {
        private final List<Status> statusList = new ArrayList<>();
        private final List<StatusListener> listenerList = new ArrayList<>();

        @Override
        public void add(Status status) {
            statusList.add(status);
        }

        @Override
        public List<Status> getCopyOfStatusList() {
            return new ArrayList<>(statusList);
        }

        @Override
        public int getCount() {
            return statusList.size();
        }

        @Override
        public boolean add(StatusListener listener) {
            return listenerList.add(listener);
        }

        @Override
        public void remove(StatusListener listener) {
            listenerList.remove(listener);
        }

        @Override
        public void clear() {
            statusList.clear();
        }

        @Override
        public List<StatusListener> getCopyOfStatusListenerList() {
            return new ArrayList<>(listenerList);
        }
    }

    /** Minimal {@link Context} implementation exposing only {@link #getStatusManager()}. */
    private static class SimpleContext implements Context {
        private final StatusManager statusManager = new SimpleStatusManager();

        @Override
        public StatusManager getStatusManager() {
            return statusManager;
        }

        // -----------------------------------------------------------------
        // The remaining Context methods are not needed for the tests.
        // They are implemented with trivial defaults or throw
        // UnsupportedOperationException to make the stub compile.
        // -----------------------------------------------------------------
        @Override public Object getObject(String key) { return null; }
        @Override public void putObject(String key, Object value) { }
        @Override public String getProperty(String key) { return null; }
        @Override public void putProperty(String key, String value) { }
        @Override public Map<String, String> getCopyOfPropertyMap() { return Collections.emptyMap(); }
        @Override public String getName() { return "testContext"; }
        @Override public void setName(String name) { }
        @Override public long getBirthTime() { return System.currentTimeMillis(); }
        @Override public Object getConfigurationLock() { return new Object(); }
        @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
        @Override public ExecutorService getExecutorService() { return null; }
        @Override public ExecutorService getAlternateExecutorService() { return null; }
        @Override public void register(LifeCycle component) { }
        @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
        @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
        @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
        @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
        @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
    }

    /** Simple {@link StatusListener} stub – no behaviour needed. */
    private static class DummyStatusListener implements StatusListener {
        @Override public void addStatusEvent(Status status) { }
        @Override public void addInfo(String msg) { }
        @Override public void addInfo(String msg, Throwable ex) { }
        @Override public void addWarn(String msg) { }
        @Override public void addWarn(String msg, Throwable ex) { }
        @Override public void addError(String msg) { }
        @Override public void addError(String msg, Throwable ex) { }
        @Override public void addError(Status status) { }
        @Override public void addInfo(Status status) { }
        @Override public void addWarn(Status status) { }
        @Override public void reset() { }
        @Override public List<Status> getCopyOfStatusList() { return Collections.emptyList(); }
        @Override public int getCount() { return 0; }
        @Override public void start() { }
        @Override public void stop() { }
        @Override public boolean isStarted() { return true; }
    }

    private SimpleContext context;
    private SimpleStatusManager manager;
    private StatusUtil util;

    @Before
    public void setUp() {
        context = new SimpleContext();
        manager = (SimpleStatusManager) context.getStatusManager();
        util = new StatusUtil(context);
    }

    // -----------------------------------------------------------------
    // 1. static boolean contextHasStatusListener(Context)
    // -----------------------------------------------------------------
    @Test
    public void testContextHasStatusListener_trueWhenListenerPresent() {
        DummyStatusListener listener = new DummyStatusListener();
        manager.add(listener);
        assertTrue(StatusUtil.contextHasStatusListener(context));
    }

    @Test
    public void testContextHasStatusListener_falseWhenNoListeners() {
        assertFalse(StatusUtil.contextHasStatusListener(context));
    }

    @Test
    public void testContextHasStatusListener_falseWhenManagerIsNull() {
        Context ctxWithNullManager = new Context() {
            @Override public StatusManager getStatusManager() { return null; }
            // other methods can stay unimplemented for the test
            @Override public Object getObject(String key) { return null; }
            @Override public void putObject(String key, Object value) { }
            @Override public String getProperty(String key) { return null; }
            @Override public void putProperty(String key, String value) { }
            @Override public Map<String, String> getCopyOfPropertyMap() { return null; }
            @Override public String getName() { return null; }
            @Override public void setName(String name) { }
            @Override public long getBirthTime() { return 0; }
            @Override public Object getConfigurationLock() { return null; }
            @Override public ScheduledExecutorService getScheduledExecutorService() { return null; }
            @Override public ExecutorService getExecutorService() { return null; }
            @Override public ExecutorService getAlternateExecutorService() { return null; }
            @Override public void register(LifeCycle component) { }
            @Override public void addScheduledFuture(java.util.concurrent.ScheduledFuture<?> scheduledFuture) { }
            @Override public SequenceNumberGenerator getSequenceNumberGenerator() { return null; }
            @Override public void setSequenceNumberGenerator(SequenceNumberGenerator sequenceNumberGenerator) { }
            @Override public void addConfigurationEventListener(ConfigurationEventListener listener) { }
            @Override public void fireConfigurationEvent(ConfigurationEvent configurationEvent) { }
        };
        assertFalse(StatusUtil.contextHasStatusListener(ctxWithNullManager));
    }

    // -----------------------------------------------------------------
    // 2. static List<Status> filterStatusListByTimeThreshold(List<Status>, long)
    // -----------------------------------------------------------------
    @Test
    public void testFilterStatusListByTimeThreshold() {
        long now = System.currentTimeMillis();
        Status s1 = new InfoStatus("old", this);
        s1 = new InfoStatus("old", this) {
            @Override public long getTimestamp() { return now - 1000; }
        };
        Status s2 = new InfoStatus("new", this) {
            @Override public long getTimestamp() { return now + 1000; }
        };
        List<Status> raw = Arrays.asList(s1, s2);
        List<Status> filtered = StatusUtil.filterStatusListByTimeThreshold(raw, now);
        assertEquals(1, filtered.size());
        assertEquals("new", filtered.get(0).getMessage());
    }

    // -----------------------------------------------------------------
    // 3. void addInfo(Object, String) / addWarn / addError
    // -----------------------------------------------------------------
    @Test
    public void testAddInfoAddsInfoStatus() {
        util.addInfo(this, "info message");
        assertEquals(1, manager.getCount());
        Status stored = manager.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof InfoStatus);
        assertEquals("info message", stored.getMessage());
    }

    @Test
    public void testAddWarnAddsWarnStatus() {
        util.addWarn(this, "warn message");
        assertEquals(1, manager.getCount());
        Status stored = manager.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof WarnStatus);
        assertEquals("warn message", stored.getMessage());
    }

    @Test
    public void testAddErrorAddsErrorStatusWithThrowable() {
        RuntimeException ex = new RuntimeException("boom");
        util.addError(this, "error message", ex);
        assertEquals(1, manager.getCount());
        Status stored = manager.getCopyOfStatusList().get(0);
        assertTrue(stored instanceof ErrorStatus);
        assertEquals("error message", stored.getMessage());
        assertSame(ex, stored.getThrowable());
    }

    // -----------------------------------------------------------------
    // 4. boolean hasXMLParsingErrors(long) / noXMLParsingErrorsOccurred(long)
    // -----------------------------------------------------------------
    @Test
    public void testHasXMLParsingErrorsDetectsErrorStatusWithXMLMessage() {
        // CoreConstants.XML_PARSING is a constant string; we just need it in the message
        String xmlMsg = CoreConstants.XML_PARSING + " something bad";
        util.addError(this, xmlMsg, new IllegalStateException());
        assertTrue(util.hasXMLParsingErrors(0));
        assertFalse(util.noXMLParsingErrorsOccurred(0));
    }

    @Test
    public void testHasXMLParsingErrors_respectsThreshold() throws InterruptedException {
        // status older than threshold should be ignored
        util.addError(this, CoreConstants.XML_PARSING + " old", new IllegalStateException());
        Thread.sleep(5);
        long threshold = System.currentTimeMillis();
        Thread.sleep(5);
        util.addError(this, CoreConstants.XML_PARSING + " new", new IllegalStateException());

        assertTrue(util.hasXMLParsingErrors(threshold)); // only the new one counts
    }

    // -----------------------------------------------------------------
    // 5. int getHighestLevel(long)
    // -----------------------------------------------------------------
    @Test
    public void testGetHighestLevel() {
        util.addInfo(this, "info");
        util.addWarn(this, "warn");
        util.addError(this, "error", new Exception());

        // threshold 0 -> all statuses considered
        assertEquals(Status.ERROR, util.getHighestLevel(0));

        // threshold after the error status timestamp -> only info/warn remain
        long afterError = System.currentTimeMillis() + 1;
        assertEquals(Status.WARN, util.getHighestLevel(afterError));
    }

    // -----------------------------------------------------------------
    // 6. boolean isErrorFree(long) / isWarningOrErrorFree(long)
    // -----------------------------------------------------------------
    @Test
    public void testIsErrorFreeAndWarningOrErrorFree() {
        util.addInfo(this, "info");
        assertTrue(util.isErrorFree(0));
        assertTrue(util.isWarningOrErrorFree(0));

        util.addWarn(this, "warn");
        assertTrue(util.isErrorFree(0));
        assertTrue(util.isWarningOrErrorFree(0)); // warning is allowed for this method

        util.addError(this, "error", new Exception());
        assertFalse(util.isErrorFree(0));
        assertFalse(util.isWarningOrErrorFree(0));
    }

    // -----------------------------------------------------------------
    // 7. boolean containsMatch(long, int, String)
    //    boolean containsMatch(int, String)
    //    boolean containsMatch(String)
    // -----------------------------------------------------------------
    @Test
    public void testContainsMatchWithLevelAndThreshold() {
        util.addInfo(this, "alpha123");
        util.addWarn(this, "beta456");
        util.addError(this, "gamma789", new Exception());

        assertTrue(util.containsMatch(0, Status.WARN, "beta"));
        assertFalse(util.containsMatch(0, Status.INFO, "beta"));
    }

    @Test
    public void testContainsMatchLevelOnly() {
        util.addInfo(this, "matchMe");
        assertTrue(util.containsMatch(Status.INFO, "match"));
        assertFalse(util.containsMatch(Status.ERROR, "match"));
    }

    @Test
    public void testContainsMatchRegexOnly() {
        util.addInfo(this, "xyz-123");
        util.addWarn(this, "xyz-456");
        assertTrue(util.containsMatch("^xyz-\\d{3}$"));
        assertTrue(util.containsMatch("^xyz-456$"));
        assertFalse(util.containsMatch("^abc"));
    }

    // -----------------------------------------------------------------
    // 8. int levelCount(int, long)
    // -----------------------------------------------------------------
    @Test
    public void testLevelCount() {
        util.addInfo(this, "i1");
        util.addInfo(this, "i2");
        util.addWarn(this, "w1");
        assertEquals(2, util.levelCount(Status.INFO, 0));
        assertEquals(1, util.levelCount(Status.WARN, 0));
    }

    // -----------------------------------------------------------------
    // 9. int matchCount(String)
    // -----------------------------------------------------------------
    @Test
    public void testMatchCount() {
        util.addInfo(this, "apple");
        util.addWarn(this, "apricot");
        util.addError(this, "banana", new Exception());
        assertEquals(2, util.matchCount("^ap"));
        assertEquals(0, util.matchCount("^zz"));
    }

    // -----------------------------------------------------------------
    // 10. boolean containsException(Class<?>) / containsException(Class<?>, String)
    // -----------------------------------------------------------------
    @Test
    public void testContainsExceptionSimple() {
        Exception ex = new IllegalArgumentException("bad argument");
        util.addError(this, "oops", ex);
        assertTrue(util.containsException(IllegalArgumentException.class));
        assertFalse(util.containsException(NullPointerException.class));
    }

    @Test
    public void testContainsExceptionWithMessageRegex() {
        Exception ex = new IllegalStateException("state is invalid");
        util.addError(this, "oops2", ex);
        assertTrue(util.containsException(IllegalStateException.class, "^state"));
        assertFalse(util.containsException(IllegalStateException.class, "^other"));
    }

    @Test
    public void testContainsExceptionThroughCauseChain() {
        Exception root = new IllegalArgumentException("root cause");
        Exception wrapper = new RuntimeException("wrapper", root);
        util.addError(this, "nested", wrapper);
        assertTrue(util.containsException(IllegalArgumentException.class));
    }

    // -----------------------------------------------------------------
    // 11. long timeOfLastReset()
    // -----------------------------------------------------------------
    @Test
    public void testTimeOfLastResetFound() {
        // add a normal status first
        util.addInfo(this, "normal");

        // add reset status
        long resetTime = System.currentTimeMillis();
        Status resetStatus = new InfoStatus(CoreConstants.RESET_MSG_PREFIX, this) {
            @Override public long getTimestamp() { return resetTime; }
        };
        manager.add(resetStatus);

        // later status should not affect the result
        util.addError(this, "later error", new Exception());

        assertEquals(resetTime, util.timeOfLastReset());
    }

    @Test
    public void testTimeOfLastResetNotFound() {
        util.addInfo(this, "nothing");
        assertEquals(-1L, util.timeOfLastReset());
    }

    // -----------------------------------------------------------------
    // 12. static String diff(Status, Status)
    // -----------------------------------------------------------------
    @Test
    public void testDiffDetectsAllDifferences() {
        Status left = new InfoStatus("msg1", this) {
            @Override public int getLevel() { return Status.INFO; }
            @Override public long getTimestamp() { return 1000L; }
        };
        Status right = new WarnStatus("msg2", this) {
            @Override public int getLevel() { return Status.WARN; }
            @Override public long getTimestamp() { return 2000L; }
        };

        String diff = StatusUtil.diff(left, right);
        assertThat(diff, org.hamcrest.Matchers.allOf(
                org.hamcrest.Matchers.containsString("left.level " + Status.INFO + " != right.level " + Status.WARN),
                org.hamcrest.Matchers.containsString("left.timestamp 1000 != right.timestamp 2000"),
                org.hamcrest.Matchers.containsString("left.message msg1 != right.message msg2")
        ));
    }

    @Test
    public void testDiffWhenNoDifferencesReturnsEmptyString() {
        Status s1 = new InfoStatus("same", this);
        Status s2 = new InfoStatus("same", this);
        assertEquals("", StatusUtil.diff(s1, s2));
    }
}
